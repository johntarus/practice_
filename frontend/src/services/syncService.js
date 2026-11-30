import { db } from "../database/offlineDb";
import axios from "axios";

const API_URL = "http://localhost:8080/api";

export async function syncClaims() {
    if (!navigator.onLine) return;

    const pendingClaims = await db.claims
        .where("status")
        .equals("PENDING_SYNC")
        .toArray();

    for (const claim of pendingClaims) {
        try {
            await axios.post(
                `${API_URL}/claims`,
                {
                    customerName: claim.customerName,
                    policyNumber: claim.policyNumber,
                    incidentDescription: claim.incidentDescription,
                    claimAmount: claim.claimAmount
                },
                {
                    headers: {
                        "Idempotency-Key": claim.idempotencyKey
                    }
                }
            );

            await db.claims.update(claim.id, {
                status: "SYNCED"
            });

        } catch (error) {
            if (!error.response) {
                // Network failure: keep it pending for retry.
                continue;
            }

            if (error.response.status === 409) {
                // Handle a business conflict separately.
                await db.claims.update(claim.id, {
                    status: "SYNC_CONFLICT"
                });
            }
        }
    }
}