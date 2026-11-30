import { createRouter, createWebHistory } from 'vue-router'

import DashboardView from '../views/DashboardView.vue'

const router = createRouter({
    history: createWebHistory(import.meta.env.BASE_URL),
    routes: [
        {
            path: '/',
            component: DashboardView,
        },
        {
            path: '/claims',
            component: () => import('../views/ClaimsView.vue'),
        },
        {
            path: '/claims/create',
            component: () => import('../views/CreateClaimView.vue'),
        },
    ],
})

export default router