import '@fontsource-variable/source-sans-3'
import '@fontsource-variable/source-serif-4'
import { StrictMode } from 'react'
import { createRoot } from 'react-dom/client'
import { BrowserRouter } from 'react-router'
import { App } from './App.tsx'
import { ProvedorDeAvisos } from './componentes/Avisos.tsx'
import './estilos.css'

createRoot(document.getElementById('raiz')!).render(
  <StrictMode>
    <BrowserRouter>
      <ProvedorDeAvisos>
        <App />
      </ProvedorDeAvisos>
    </BrowserRouter>
  </StrictMode>,
)
