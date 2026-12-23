import { useState, type ReactNode } from 'react'
import { consulta, requisitar } from '../api.ts'
import { useAviso } from '../componentes/Avisos.tsx'
import { Conteudo, Paginacao } from '../componentes/Estados.tsx'
import { Campo, DialogoFormulario } from '../componentes/Formulario.tsx'
import type { Pagina } from '../tipos.ts'
import { useCarregar } from '../useCarregar.ts'

interface Props<T> {
  titulo: string
  singular: string
  recurso: string
  descrever: (item: T) => ReactNode
  /** `item` ausente significa cadastro novo. */
  campos: (erros: Record<string, string>, item?: T) => ReactNode
  corpo: (dados: FormData) => unknown
  extras?: ReactNode
  /** Query string fixa somada à busca. */
  filtroFixo?: string
}

/** Listagem com busca, criação e edição, comum aos três cadastros. */
export function Cadastro<T extends { id: number; nome: string }>({ titulo, singular, recurso, descrever, campos, corpo, extras, filtroFixo }: Props<T>) {
  const avisar = useAviso()
  const [nome, setNome] = useState('')
  const [pagina, setPagina] = useState(0)
  const [editando, setEditando] = useState<{ item?: T }>()
  const busca = consulta({ nome, page: pagina, size: 10, sort: 'nome' })
    + (filtroFixo ? `&${filtroFixo.slice(1)}` : '')
  const lista = useCarregar(`${recurso}${busca}`, (sinal) => requisitar<Pagina<T>>(`/${recurso}${busca}`, { sinal }))

  return (
    <>
      <div className="cabecalho">
        <h1>{titulo}</h1>
        <div className="acoes">
          {extras}
          <button type="button" className="primario" onClick={() => setEditando({})}>Novo {singular}</button>
        </div>
      </div>
      <form className="filtros" role="search" onSubmit={(e) => e.preventDefault()}>
        <Campo rotulo="Buscar por nome">
          <input type="search" value={nome} onChange={(e) => { setNome(e.target.value); setPagina(0) }} />
        </Campo>
      </form>
      <Conteudo carregando={lista.carregando} erro={lista.erro} aoTentar={lista.recarregar}
        temDados={!!lista.dados} vazio={lista.dados?.content.length === 0}
        mensagemVazio={<p>{nome ? 'Nenhum resultado para essa busca.' : `Nenhum ${singular} cadastrado ainda.`}</p>}>
        <ul className="registros">
          {lista.dados?.content.map((item) => (
            <li key={item.id}>
              <div>{descrever(item)}</div>
              <button type="button" aria-label={`Editar ${item.nome}`} onClick={() => setEditando({ item })}>Editar</button>
            </li>
          ))}
        </ul>
        <Paginacao pagina={pagina} total={lista.dados?.page.totalPages ?? 0} aoMudar={setPagina} />
      </Conteudo>
      {editando && (
        <DialogoFormulario titulo={editando.item ? `Editar ${editando.item.nome}` : `Novo ${singular}`} rotuloEnviar="Salvar"
          aoFechar={() => setEditando(undefined)} aoEnviar={async (dados) => {
            await requisitar(`/${recurso}${editando.item ? `/${editando.item.id}` : ''}`,
              { metodo: editando.item ? 'PUT' : 'POST', corpo: corpo(dados) })
            avisar('Cadastro salvo.')
            lista.recarregar()
          }}>
          {(erros) => campos(erros, editando.item)}
        </DialogoFormulario>
      )}
    </>
  )
}
