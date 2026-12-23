import react from '@vitejs/plugin-react'
import { defineConfig } from 'vite'

// A API não tem autenticação: o servidor de desenvolvimento só escuta na própria máquina.
const servidor = {
  host: '127.0.0.1',
  port: 5173,
  strictPort: true,
  proxy: { '/api': 'http://127.0.0.1:8080' },
}

export default defineConfig({
  plugins: [react()],
  server: servidor,
  preview: servidor,
})
