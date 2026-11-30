import './assets/main.css'

import { createApp } from 'vue'
import App from './App.vue'
import router from './router'
import { startAutoSync } from './services/syncService'

createApp(App)
    .use(router)
    .mount('#app')

// Push any claims saved offline: now, whenever we come back online, and every 30s
startAutoSync()
