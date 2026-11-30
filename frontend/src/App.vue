
<script setup>
import {
  LayoutDashboard,
  FileText,
  PlusCircle,
  Settings,
  ShieldCheck
} from 'lucide-vue-next'
import { ref, onMounted, onUnmounted } from 'vue'

const isOnline = ref(navigator.onLine)

const updateOnlineStatus = () => {
  isOnline.value = navigator.onLine
}

onMounted(() => {
  window.addEventListener('online', updateOnlineStatus)
  window.addEventListener('offline', updateOnlineStatus)
})

onUnmounted(() => {
  window.removeEventListener('online', updateOnlineStatus)
  window.removeEventListener('offline', updateOnlineStatus)
})
</script>

<template>
  <div class="min-h-screen bg-slate-50 flex">
    <!-- Sidebar -->
    <aside class="w-64 bg-slate-900 text-white hidden md:flex flex-col">
      <div class="p-6 flex items-center gap-3">
        <ShieldCheck class="text-blue-400" :size="28" />
        <h1 class="text-xl font-bold">Claims Portal</h1>
      </div>

      <nav class="px-4 space-y-2">
        <RouterLink
            to="/"
            class="flex items-center gap-3 p-3 rounded-lg hover:bg-slate-800"
        >
          <LayoutDashboard :size="20" />
          Dashboard
        </RouterLink>

        <RouterLink
            to="/claims"
            class="flex items-center gap-3 p-3 rounded-lg hover:bg-slate-800"
        >
          <FileText :size="20" />
          Claims
        </RouterLink>

        <RouterLink
            to="/claims/create"
            class="flex items-center gap-3 p-3 rounded-lg hover:bg-slate-800"
        >
          <PlusCircle :size="20" />
          New Claim
        </RouterLink>
      </nav>

      <div class="mt-auto p-4">
        <div class="flex items-center gap-3 p-3 text-slate-400">
          <Settings :size="20" />
          Settings
        </div>
      </div>
    </aside>

    <!-- Main content -->
    <main class="flex-1 min-w-0">
      <div
          v-if="!isOnline"
          class="bg-amber-100 text-amber-800 px-6 py-3 text-sm"
      >
        You are offline. Some features may be unavailable until your
        internet connection is restored.
      </div>
      <header class="bg-white border-b border-slate-200 px-6 py-4">
        <h2 class="text-lg font-semibold text-slate-800">
          Claims Management
        </h2>
        <p class="text-sm text-slate-500">
          Manage and track insurance claims
        </p>
      </header>

      <section class="p-6">
        <RouterView />
      </section>
    </main>
  </div>
</template>
