
<script setup>
import { ref, computed, onMounted, onUnmounted, watch } from 'vue'
import { useRoute } from 'vue-router'
import { Search, RefreshCw } from 'lucide-vue-next'
import { getAllClaims, updateClaimStatus } from '../services/claimService'
import { getLocalClaims, lastSyncedAt } from '../services/syncService'

const route = useRoute()
const savedOffline = ref(route.query.savedOffline === '1')

const claims = ref([])
const localClaims = ref([]) // claims waiting in the offline outbox
const showingCached = ref(false) // true when the service worker served the list from cache
const loading = ref(false)
const error = ref('')
const searchQuery = ref('')
const selectedStatus = ref('ALL')
const updatingClaimId = ref(null)

const statuses = [
  'SUBMITTED',
  'UNDER_REVIEW',
  'APPROVED',
  'REJECTED',
  'SETTLED',
]

// Local (unsynced) claims first, then server claims
const allClaims = computed(() => [
  ...localClaims.value.map(c => ({ ...c, id: `local-${c.id}`, isLocal: true })),
  ...claims.value,
])

const filteredClaims = computed(() => {
  return allClaims.value.filter(claim => {
    const query = searchQuery.value.toLowerCase()

    const matchesSearch =
        claim.customerName.toLowerCase().includes(query) ||
        claim.policyNumber.toLowerCase().includes(query)

    const matchesStatus =
        selectedStatus.value === 'ALL' ||
        claim.status === selectedStatus.value

    return matchesSearch && matchesStatus
  })
})

const fetchClaims = async () => {
  loading.value = true
  error.value = ''

  // Local claims load even when offline
  localClaims.value = await getLocalClaims()

  try {
    claims.value = await getAllClaims()
    // Succeeded while offline = the service worker answered from its cache
    showingCached.value = !navigator.onLine
  } catch (err) {
    console.error(err)
    error.value = navigator.onLine
        ? 'Failed to load claims.'
        : 'You are offline. Showing claims saved on this device only.'
  } finally {
    loading.value = false
  }
}

const handleStatusChange = async (claim, event) => {
  const newStatus = event.target.value
  const previousStatus = claim.status

  if (newStatus === previousStatus) return

  updatingClaimId.value = claim.id
  error.value = ''

  try {
    const updatedClaim = await updateClaimStatus(
        claim.id,
        newStatus
    )

    const index = claims.value.findIndex(
        item => item.id === claim.id
    )

    if (index !== -1) {
      claims.value[index] = updatedClaim
    }
  } catch (err) {
    console.error(err)
    error.value = 'Unable to update claim status.'
    event.target.value = previousStatus
  } finally {
    updatingClaimId.value = null
  }
}

const formatAmount = amount => {
  return new Intl.NumberFormat('en-KE', {
    style: 'currency',
    currency: 'KES',
    maximumFractionDigits: 2,
  }).format(amount)
}

const formatDate = date => {
  return new Date(date).toLocaleDateString('en-KE')
}

const statusClasses = status => {
  const classes = {
    SUBMITTED: 'bg-blue-100 text-blue-700',
    UNDER_REVIEW: 'bg-amber-100 text-amber-700',
    APPROVED: 'bg-green-100 text-green-700',
    REJECTED: 'bg-red-100 text-red-700',
    SETTLED: 'bg-emerald-100 text-emerald-700',
    PENDING_SYNC: 'bg-orange-100 text-orange-700',
    FAILED: 'bg-red-100 text-red-700',
  }

  return classes[status] || 'bg-slate-100 text-slate-700'
}

onMounted(() => {
  fetchClaims()
  window.addEventListener('online', fetchClaims) // swap cached list for fresh data
})

onUnmounted(() => {
  window.removeEventListener('online', fetchClaims)
})

// Reload once the background sync has pushed claims to the server
watch(lastSyncedAt, fetchClaims)
</script>

<template>
  <div class="space-y-6">

    <!-- Page heading -->
    <div class="flex flex-col sm:flex-row sm:items-center sm:justify-between gap-4">
      <div>
        <h1 class="text-2xl font-bold text-slate-900">
          Claims
        </h1>
        <p class="text-slate-500 mt-1">
          Manage and track insurance claims.
        </p>
      </div>

      <RouterLink
          to="/claims/create"
          class="bg-blue-600 text-white px-4 py-2.5 rounded-lg text-sm font-medium hover:bg-blue-700"
      >
        + Create Claim
      </RouterLink>
    </div>

    <!-- Saved offline notice -->
    <div
        v-if="savedOffline"
        class="bg-amber-50 text-amber-800 p-3 rounded-lg text-sm flex justify-between"
    >
      Claim saved on this device. It will sync automatically when you're back online.
      <button @click="savedOffline = false" class="underline ml-2">Dismiss</button>
    </div>

    <!-- Cached data notice -->
    <div
        v-if="showingCached"
        class="bg-slate-100 text-slate-600 p-3 rounded-lg text-sm"
    >
      You are offline. Showing the last loaded claims; status changes are disabled until you reconnect.
    </div>

    <!-- Error message -->
    <div
        v-if="error"
        class="bg-red-50 text-red-700 p-3 rounded-lg text-sm"
    >
      {{ error }}
    </div>

    <!-- Search and filters -->
    <div class="bg-white border border-slate-200 rounded-xl p-4">
      <div class="flex flex-col md:flex-row gap-3">

        <div class="relative flex-1">
          <Search
              class="absolute left-3 top-3 text-slate-400"
              :size="18"
          />

          <input
              v-model="searchQuery"
              type="text"
              placeholder="Search customer or policy number..."
              class="w-full border rounded-lg pl-10 pr-4 py-2.5 outline-none focus:ring-2 focus:ring-blue-500"
          />
        </div>

        <select
            v-model="selectedStatus"
            class="border rounded-lg px-4 py-2.5 outline-none focus:ring-2 focus:ring-blue-500"
        >
          <option value="ALL">All statuses</option>

          <option
              v-for="status in statuses"
              :key="status"
              :value="status"
          >
            {{ status.replace('_', ' ') }}
          </option>
        </select>

        <button
            @click="fetchClaims"
            :disabled="loading"
            class="border rounded-lg px-4 py-2.5 flex items-center justify-center gap-2 hover:bg-slate-50 disabled:opacity-50"
        >
          <RefreshCw :size="16" />
          Refresh
        </button>
      </div>
    </div>

    <!-- Claims table -->
    <div class="bg-white border border-slate-200 rounded-xl overflow-hidden">

      <div v-if="loading" class="text-center py-12 text-slate-500">
        Loading claims...
      </div>

      <div
          v-else-if="filteredClaims.length === 0"
          class="text-center py-12 text-slate-400"
      >
        No claims found.
      </div>

      <div v-else class="overflow-x-auto">
        <table class="w-full text-sm text-left whitespace-nowrap">

          <thead class="bg-slate-50 text-slate-500">
          <tr>
            <th class="px-5 py-4">Customer</th>
            <th class="px-5 py-4">Policy Number</th>
            <th class="px-5 py-4">Claim Amount</th>
            <th class="px-5 py-4">Date Submitted</th>
            <th class="px-5 py-4">Status</th>
          </tr>
          </thead>

          <tbody>
          <tr
              v-for="claim in filteredClaims"
              :key="claim.id"
              class="border-t hover:bg-slate-50"
          >
            <td class="px-5 py-4 font-medium text-slate-900">
              {{ claim.customerName }}
            </td>

            <td class="px-5 py-4 text-slate-600">
              {{ claim.policyNumber }}
            </td>

            <td class="px-5 py-4 text-slate-700">
              {{ formatAmount(claim.claimAmount) }}
            </td>

            <td class="px-5 py-4 text-slate-600">
              {{ formatDate(claim.createdAt) }}
            </td>

            <td class="px-5 py-4">
              <div class="flex items-center gap-2">
                  <span
                      :class="statusClasses(claim.status)"
                      class="px-2.5 py-1 rounded-full text-xs font-medium"
                  >
                    {{ claim.status.replace('_', ' ') }}
                  </span>

                <span
                    v-if="claim.isLocal && claim.error"
                    class="text-xs text-red-600"
                    :title="claim.error"
                >
                  {{ claim.error }}
                </span>

                <select
                    v-if="!claim.isLocal"
                    :value="claim.status"
                    :disabled="updatingClaimId === claim.id || showingCached"
                    @change="handleStatusChange(claim, $event)"
                    class="border rounded-md px-2 py-1 text-xs bg-white disabled:opacity-50"
                >
                  <option
                      v-for="status in statuses"
                      :key="status"
                      :value="status"
                  >
                    {{ status.replace('_', ' ') }}
                  </option>
                </select>
              </div>
            </td>
          </tr>
          </tbody>

        </table>
      </div>

      <div class="border-t px-5 py-4 text-sm text-slate-500">
        Showing {{ filteredClaims.length }} of {{ allClaims.length }} claims
      </div>
    </div>
  </div>
</template>
