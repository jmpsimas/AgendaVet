import type { ReactNode } from 'react'

interface Props {
  carregando: boolean
  erro?: Error
  temDados: boolean
  vazio: boolean
  aoTentar: () => void
  mensagemVazio: ReactNode
  children: ReactNode
}

export function Conteudo({ carregando, erro, temDados, vazio, aoTentar, mensagemVazio, children }: Props) {
  if (erro) {
    return (
      <div className="estado erro" role="alert">
        <p>{erro.message}</p>
        <button type="button" onClick={aoTentar}>Tentar novamente</button>
      </div>
    )
  }
  if (!temDados) return <p className="estado" aria-busy="true">Carregando…</p>
  if (vazio) return <div className="estado">{mensagemVazio}</div>
  return <div aria-busy={carregando}>{children}</div>
}

export function Paginacao({ pagina, total, aoMudar }: { pagina: number; total: number; aoMudar: (p: number) => void }) {
  if (total <= 1) return null
  return (
    <nav className="paginacao" aria-label="Paginação">
      <button type="button" disabled={pagina === 0} onClick={() => aoMudar(pagina - 1)}>Anterior</button>
      <span>Página {pagina + 1} de {total}</span>
      <button type="button" disabled={pagina + 1 >= total} onClick={() => aoMudar(pagina + 1)}>Próxima</button>
    </nav>
  )
}
