import { useEffect, useId, useRef, useState, type FormEvent, type ReactElement, type ReactNode, cloneElement } from 'react'
import { ErroApi } from '../api.ts'

type Erros = Record<string, string>

interface Props {
  titulo: string
  rotuloEnviar: string
  aoFechar: () => void
  /** Deve lançar ErroApi em caso de falha; o diálogo permanece aberto com o que foi digitado. */
  aoEnviar: (dados: FormData) => Promise<void>
  children: (erros: Erros) => ReactNode
}

export function DialogoFormulario({ titulo, rotuloEnviar, aoFechar, aoEnviar, children }: Props) {
  const ref = useRef<HTMLDialogElement>(null)
  const origem = useRef(document.activeElement)
  const idTitulo = useId()
  const [enviando, setEnviando] = useState(false)
  const [erro, setErro] = useState<{ mensagem: string; campos: Erros }>()

  useEffect(() => {
    const dialogo = ref.current
    const anterior = origem.current
    if (!dialogo?.open) dialogo?.showModal()
    // Ao desmontar, o foco volta a quem abriu o diálogo.
    return () => queueMicrotask(() => {
      if (!dialogo?.isConnected && anterior instanceof HTMLElement) anterior.focus()
    })
  }, [])

  async function enviar(evento: FormEvent<HTMLFormElement>) {
    evento.preventDefault()
    setEnviando(true)
    setErro(undefined)
    try {
      await aoEnviar(new FormData(evento.currentTarget))
      aoFechar()
    } catch (e) {
      setErro({ mensagem: (e as Error).message, campos: e instanceof ErroApi ? e.campos : {} })
      setEnviando(false)
    }
  }

  return (
    <dialog ref={ref} aria-labelledby={idTitulo} onClose={aoFechar}>
      <form onSubmit={enviar} noValidate>
        <h2 id={idTitulo}>{titulo}</h2>
        {erro && <p className="estado erro" role="alert">{erro.mensagem}</p>}
        {children(erro?.campos ?? {})}
        <div className="acoes">
          <button type="button" onClick={aoFechar}>Voltar</button>
          <button type="submit" className="primario" disabled={enviando}>{enviando ? 'Salvando…' : rotuloEnviar}</button>
        </div>
      </form>
    </dialog>
  )
}

/** Rótulo visível e erro ligado ao controle. */
export function Campo({ rotulo, erro, children }: { rotulo: string; erro?: string; children: ReactElement<Record<string, unknown>> }) {
  const id = useId()
  return (
    <div className="campo">
      <label htmlFor={id}>{rotulo}</label>
      {cloneElement(children, { id, 'aria-invalid': erro ? true : undefined, 'aria-describedby': erro ? `${id}-erro` : undefined })}
      {erro && <small id={`${id}-erro`}>{erro}</small>}
    </div>
  )
}

export const texto = (dados: FormData, nome: string) => String(dados.get(nome) ?? '').trim()
