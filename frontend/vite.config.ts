
import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import tailwindcss from '@tailwindcss/vite'
import { VitePWA } from 'vite-plugin-pwa'

export default defineConfig({
  plugins: [
    vue(),
    tailwindcss(),
    VitePWA({
      registerType: 'autoUpdate',

      manifest: {
        name: 'Claims Management Portal',
        short_name: 'Claims Portal',
        description: 'Insurance claims management application',
        theme_color: '#0f172a',
        background_color: '#f8fafc',
        display: 'standalone',
        start_url: '/',
        scope: '/',
        icons: [
          {
            src: '/icons/icon.svg',
            sizes: 'any',
            type: 'image/svg+xml',
            purpose: 'any',
          },
        ],
      },

      workbox: {
        globPatterns: ['**/*.{js,css,html,ico,png,svg,woff2}'],

        // Cache claim reads so the list still shows when offline.
        // NetworkFirst: try the API; on failure (or after 5s) serve the last cached response.
        runtimeCaching: [
          {
            urlPattern: ({ url }) => url.pathname.startsWith('/api/claims'),
            handler: 'NetworkFirst',
            method: 'GET',
            options: {
              cacheName: 'claims-api',
              networkTimeoutSeconds: 5,
              expiration: {
                maxEntries: 50,
                maxAgeSeconds: 60 * 60 * 24, // 1 day: don't keep customer data around longer
              },
              cacheableResponse: { statuses: [200] },
            },
          },
        ],
      },
    }),
  ],
})
