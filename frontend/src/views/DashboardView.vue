

<script setup>
import { ref, computed, onMounted } from 'vue'
import { getAllClaims } from '../services/claimService'

const claims = ref([])
const loading = ref(false)
const error = ref('')

const totalClaims = computed(() => claims.value.length)

const submittedClaims = computed(() =>
    claims.value.filter(claim => claim.status === 'SUBMITTED').length
)

const underReviewClaims = computed(() =>
    claims.value.filter(claim => claim.status === 'UNDER_REVIEW').length
)

const settledClaims = computed(() =>
    claims.value.filter(claim => claim.status === 'SETTLED').length
)

const recentClaims = computed(() =>
    [...claims.value]
        .sort((a, b) => new Date(b.createdAt) - new Date(a.createdAt))
        .slice(0, 5)
)

const fetchClaims = async () => {
  loading.value = true
  error.value = ''

  try {
    claims.value = await getAllClaims()
  } catch (err) {
    console.error('Failed to fetch claims:', err)
    error.value = 'Unable to load claims. Please try again.'
  } finally {
    loading.value = false
  }
}

onMounted(fetchClaims)
</script>

<template>
  <div class="space-y-6">
    <div>
      <h1 class="text-2xl font-bold text-slate-900">
        Dashboard
      </h1>
      <p class="text-slate-500 mt-1">
        Overview of your insurance claims
      </p>
    </div>

    <div v-if="error" class="bg-red-50 text-red-700 p-4 rounded-lg">
      {{ error }}
      <button @click="fetchClaims" class="underline ml-2">
        Retry
      </button>
    </div>

    <!-- Statistics -->
    <div class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4">
      <div class="bg-white p-5 rounded-xl border border-slate-200">
        <p class="text-sm text-slate-500">Total Claims</p>
        <h2 class="text-3xl font-bold mt-2">{{totalClaims}}</h2>
      </div>

      <div class="bg-white p-5 rounded-xl border border-slate-200">
        <p class="text-sm text-slate-500">Submitted</p>
        <h2 class="text-3xl font-bold text-blue-600 mt-2">{{submittedClaims}}</h2>
      </div>

      <div class="bg-white p-5 rounded-xl border border-slate-200">
        <p class="text-sm text-slate-500">Under Review</p>
        <h2 class="text-3xl font-bold text-amber-600 mt-2">{{underReviewClaims}}</h2>
      </div>

      <div class="bg-white p-5 rounded-xl border border-slate-200">
        <p class="text-sm text-slate-500">Settled</p>
        <h2 class="text-3xl font-bold text-green-600 mt-2">{{settledClaims}}</h2>
      </div>
    </div>

    <!-- Recent claims -->
    <div class="bg-white rounded-xl border border-slate-200 p-5">
      <div class="flex justify-between items-center mb-5">
        <h2 class="font-semibold text-lg">Recent Claims</h2>

        <RouterLink
            to="/claims"
            class="text-blue-600 text-sm font-medium"
        >
          View all
        </RouterLink>
      </div>
      <div v-if="loading" class="text-center py-10 text-slate-500">
        Loading claims...
      </div>

      <div
          v-else-if="recentClaims.length === 0"
          class="text-center py-10 text-slate-400"
      >
        No claims available yet.
      </div>
      <table class="w-full text-sm text-left">
        <thead class="text-slate-500 border-b">
        <tr>
          <th class="py-3">Customer</th>
          <th class="py-3">Policy Number</th>
          <th class="py-3">Amount</th>
          <th class="py-3">Status</th>
        </tr>
        </thead>

        <tbody>
        <tr
            v-for="claim in recentClaims"
            :key="claim.id"
            class="border-b last:border-0"
        >
          <td class="py-4">{{ claim.customerName }}</td>
          <td class="py-4">{{ claim.policyNumber }}</td>
          <td class="py-4">
            {{ Number(claim.claimAmount).toLocaleString() }}
          </td>
          <td class="py-4">{{ claim.status }}</td>
        </tr>
        </tbody>
      </table>
    </div>
  </div>
</template>
