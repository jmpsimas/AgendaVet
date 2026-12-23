import { createContext, useContext, useEffect, useState, type ReactNode } from 'react'

const Contexto = createContext<(mensagem: string) => void>(() => {})

export const useAviso = () => useContext(Contexto)

/** Confirmações de sucesso, anunciadas por leitores de tela. */
export function ProvedorDeAvisos({ children }: { children: ReactNode }) {
  const [aviso, setAviso] = useState<{ texto: string }>()

  useEffect(() => {
    if (!aviso) return
    const tempo = setTimeout(() => setAviso(undefined), 4000)
    return () => clearTimeout(tempo)
  }, [aviso])

  return (
    <Contexto.Provider value={(texto) => setAviso({ texto })}>
      {children}
      <div className="avisos" role="status">{aviso && <p>{aviso.texto}</p>}</div>
    </Contexto.Provider>
  )
}
