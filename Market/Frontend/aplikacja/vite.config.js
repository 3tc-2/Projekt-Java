import react from '@vitejs/plugin-react'
import { defineConfig, loadEnv } from 'vite'

// https://vite.dev/config/
export default defineConfig(({ mode }) => {
  const env = loadEnv(mode, process.cwd(), '')
  // Adres backendu (Spring Boot). Gdyby się zmienił, utwórz plik .env.local z linią:
  //   BACKEND_URL=http://nowy-adres:8080
  const backend = env.BACKEND_URL || 'http://192.168.0.174:8080'

  return {
    plugins: [react()],
    server: {
      // Pozwala wejść na stronę także przez adres IP w sieci (np. http://192.168.0.84:5173).
      host: true,
      port: 5173,
      strictPort: true,
      // Przeglądarka rozmawia tylko z Vite (ten sam origin), a Vite przekazuje /api do Spring Boota.
      // Dzięki temu ciasteczko sesyjne JSESSIONID i token CSRF działają bez problemów z CORS.
      proxy: {
        '/api': {
          target: backend,
          changeOrigin: true,
          configure: (proxy) => {
            // Backend dopuszcza w CORS tylko localhost:3000 i localhost:5173.
            // Dla niego to żądanie ma być zwykłe (jak z jednego serwera), więc usuwamy
            // nagłówek Origin. Ochrona CSRF działa nadal, bo opiera się na tokenie.
            proxy.on('proxyReq', (proxyReq) => {
              proxyReq.removeHeader('origin')
            })
          },
        },
      },
    },
  }
})
