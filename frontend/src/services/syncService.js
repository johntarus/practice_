import { ref } from "vue";
import { db } from "../database/offlineDb";
import { apiClient } from "./claimService";

/*
 * Outbox pattern for offline claim creation:
 *   1. Offline submit -> claim saved to IndexedDB (Dexie) as PENDING_SYNC with a UUID idempotency key.
 *   2. When back online (online event / app start / every 30s) -> POST each pending claim.
 *   3. Success -> remove from outbox (server is now the source of truth).
 *      4xx    -> mark FAILED (bad data; retrying won't help).
 *      No response / 5xx -> keep PENDING_SYNC, retry next time.
 * The idempotency key means a retry after a lost response never creates a duplicate.
 */

const SYNC_INTERVAL_MS = 30_000;

// Shared reactive state, so any component can show the pending count
export const pendingCount = ref(0);
export const isSyncing = ref(false);
export const lastSyncedAt = ref(null); // views watch this to reload after a sync

export async function refreshPendingCount() {
    pendingCount.value = await db.claims.where("status").equals("PENDING_SYNC").count();
}

export async function saveClaimOffline(claimData, idempotencyKey = crypto.randomUUID()) {
    await db.claims.add({
        ...claimData,
        status: "PENDING_SYNC",
        idempotencyKey,
        createdAt: new Date().toISOString()
    });
    await refreshPendingCount();
}

export function getLocalClaims() {
    return db.claims.toArray();
}

export async function syncClaims() {
    // Lock: avoid two syncs sending the same claim at the same time
    if (isSyncing.value || !navigator.onLine) return 0;
    isSyncing.value = true;

    let synced = 0;
    let failed = 0;

    try {
        const pendingClaims = await db.claims
            .where("status")
            .equals("PENDING_SYNC")
            .toArray();

        for (const claim of pendingClaims) {
            try {
                await apiClient.post(
                    "/claims",
                    {
                        customerName: claim.customerName,
                        policyNumber: claim.policyNumber,
                        incidentDescription: claim.incidentDescription,
                        claimAmount: claim.claimAmount
                    },
                    { headers: { "Idempotency-Key": claim.idempotencyKey } }
                );

                await db.claims.delete(claim.id);
                synced++;
            } catch (error) {
                const status = error.response?.status;

                if (!status || status >= 500) {
                    // Network down or server error: stop now and retry on the next trigger
                    break;
                }

                // 4xx: the server rejected the data, so retrying won't help
                await db.claims.update(claim.id, {
                    status: "FAILED",
                    error: error.response.data?.message || `Rejected (${status})`
                });
                failed++;
            }
        }
    } finally {
        isSyncing.value = false;
        if (synced + failed > 0) lastSyncedAt.value = Date.now();
        await refreshPendingCount();
    }

    return synced;
}

// Call once at app start
export function startAutoSync() {
    window.addEventListener("online", syncClaims);
    setInterval(syncClaims, SYNC_INTERVAL_MS);
    refreshPendingCount();
    syncClaims();
}
