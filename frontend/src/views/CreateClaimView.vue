
<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { createClaim } from '../services/claimService'
import { saveClaimOffline } from '../services/syncService'

const router = useRouter()

const loading = ref(false)
const error = ref('')
const validationErrors = ref({})

const form = reactive({
  customerName: '',
  policyNumber: '',
  incidentDescription: '',
  claimAmount: '',
})

const validateForm = () => {
  validationErrors.value = {}

  if (!form.customerName.trim()) {
    validationErrors.value.customerName = 'Customer name is required.'
  }

  if (!form.policyNumber.trim()) {
    validationErrors.value.policyNumber = 'Policy number is required.'
  }

  if (!form.incidentDescription.trim()) {
    validationErrors.value.incidentDescription =
        'Incident description is required.'
  } else if (form.incidentDescription.length > 1000) {
    validationErrors.value.incidentDescription =
        'Description cannot exceed 1000 characters.'
  }

  const amount = Number(form.claimAmount)

  if (!form.claimAmount || !Number.isFinite(amount) || amount <= 0) {
    validationErrors.value.claimAmount =
        'Claim amount must be greater than zero.'
  }

  return Object.keys(validationErrors.value).length === 0
}

const handleSubmit = async () => {
  error.value = ''

  if (!validateForm()) {
    return
  }

  loading.value = true

  const claimData = {
    customerName: form.customerName.trim(),
    policyNumber: form.policyNumber.trim(),
    incidentDescription: form.incidentDescription.trim(),
    claimAmount: Number(form.claimAmount),
  }
  // One key per submission, reused if we fall back to offline, so the server never stores it twice
  const idempotencyKey = crypto.randomUUID()

  try {
    // navigator.onLine can say "online" with no internet, so we also fall back on network errors below
    if (!navigator.onLine) {
      await saveClaimOffline(claimData, idempotencyKey)
      await router.push({ path: '/claims', query: { savedOffline: '1' } })
      return
    }

    await createClaim(claimData, idempotencyKey)
    await router.push('/claims')
  } catch (err) {
    console.error('Failed to create claim:', err)

    if (!err.response) {
      // No response = network problem: queue it instead of losing the user's input
      await saveClaimOffline(claimData, idempotencyKey)
      await router.push({ path: '/claims', query: { savedOffline: '1' } })
      return
    }

    error.value =
        err.response?.data?.message ||
        'Unable to create claim. Please try again.'
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <div class="max-w-3xl mx-auto space-y-6">

    <div>
      <h1 class="text-2xl font-bold text-slate-900">
        Create New Claim
      </h1>

      <p class="text-slate-500 mt-1">
        Enter the details below to register an insurance claim.
      </p>
    </div>

    <form
        @submit.prevent="handleSubmit"
        class="bg-white border border-slate-200 rounded-xl p-6 space-y-5"
    >

      <div
          v-if="error"
          class="bg-red-50 text-red-700 p-3 rounded-lg text-sm"
      >
        {{ error }}
      </div>

      <!-- Customer name -->
      <div>
        <label class="block text-sm font-medium text-slate-700 mb-2">
          Customer Name
        </label>

        <input
            v-model="form.customerName"
            type="text"
            placeholder="Enter customer name"
            class="w-full border rounded-lg px-4 py-3 outline-none focus:ring-2 focus:ring-blue-500"
        />

        <p
            v-if="validationErrors.customerName"
            class="text-red-600 text-sm mt-1"
        >
          {{ validationErrors.customerName }}
        </p>
      </div>

      <!-- Policy number -->
      <div>
        <label class="block text-sm font-medium text-slate-700 mb-2">
          Policy Number
        </label>

        <input
            v-model="form.policyNumber"
            type="text"
            placeholder="e.g. APA-2026-001"
            class="w-full border rounded-lg px-4 py-3 outline-none focus:ring-2 focus:ring-blue-500"
        />

        <p
            v-if="validationErrors.policyNumber"
            class="text-red-600 text-sm mt-1"
        >
          {{ validationErrors.policyNumber }}
        </p>
      </div>

      <!-- Incident description -->
      <div>
        <label class="block text-sm font-medium text-slate-700 mb-2">
          Incident Description
        </label>

        <textarea
            v-model="form.incidentDescription"
            rows="5"
            maxlength="1000"
            placeholder="Describe what happened..."
            class="w-full border rounded-lg px-4 py-3 outline-none focus:ring-2 focus:ring-blue-500 resize-none"
        ></textarea>

        <div class="flex justify-between mt-1">
          <p
              v-if="validationErrors.incidentDescription"
              class="text-red-600 text-sm"
          >
            {{ validationErrors.incidentDescription }}
          </p>

          <span class="text-xs text-slate-400 ml-auto">
            {{ form.incidentDescription.length }}/1000
          </span>
        </div>
      </div>

      <!-- Claim amount -->
      <div>
        <label class="block text-sm font-medium text-slate-700 mb-2">
          Claim Amount (KES)
        </label>

        <input
            v-model="form.claimAmount"
            type="number"
            min="0.01"
            step="0.01"
            placeholder="Enter claim amount"
            class="w-full border rounded-lg px-4 py-3 outline-none focus:ring-2 focus:ring-blue-500"
        />

        <p
            v-if="validationErrors.claimAmount"
            class="text-red-600 text-sm mt-1"
        >
          {{ validationErrors.claimAmount }}
        </p>
      </div>

      <!-- Actions -->
      <div class="flex flex-col-reverse sm:flex-row justify-end gap-3 pt-4 border-t">

        <button
            type="button"
            @click="router.push('/claims')"
            class="border border-slate-300 px-5 py-3 rounded-lg text-slate-700 hover:bg-slate-50"
        >
          Cancel
        </button>

        <button
            type="submit"
            :disabled="loading"
            class="bg-blue-600 text-white px-6 py-3 rounded-lg font-medium hover:bg-blue-700 disabled:opacity-50"
        >
          {{ loading ? 'Submitting...' : 'Submit Claim' }}
        </button>

      </div>
    </form>
  </div>
</template>
