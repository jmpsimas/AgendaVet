import { useState } from 'react'
import { useSearchParams } from 'react-router'
import { consulta, listarTudo, requisitar } from '../api.ts'
import { ConsultaForm } from '../componentes/ConsultaForm.tsx'
import { Conteudo, Paginacao } from '../componentes/Estados.tsx'
import { Campo } from '../componentes/Formulario.tsx'
import { ListaConsultas } from '../componentes/ListaConsultas.tsx'
import { ROTULOS_STATUS, type Animal, type Consulta, type Pagina, type Veterinario } from '../tipos.ts'
import { useCarregar } from '../useCarregar.ts'

export function Consultas() {
  // Os filtros ficam no endereço: dá para voltar, recarregar e compartilhar a busca.
  const [parametros, setParametros] = useSearchParams()
  const [novo, setNovo] = useState(false)
  const filtro = (nome: string) => parametros.get(nome) ?? ''
  const pagina = Number(filtro('page'))

  const opcoes = useCarregar('filtros-consultas', async (sinal) => ({
    animais: await listarTudo<Animal>('/animais', { sort: 'nome' }, sinal),
    veterinarios: await listarTudo<Veterinario>('/veterinarios', { sort: 'nome' }, sinal),
  }))
  const busca = consulta({
    de: filtro('de'), ate: filtro('ate'), status: filtro('status'),
    animalId: filtro('animalId'), veterinarioId: filtro('veterinarioId'), page: pagina,
  })
  const lista = useCarregar(`consultas${busca}`, (sinal) =>
    requisitar<Pagina<Consulta>>(`/consultas${busca}&sort=inicio,desc&size=10`, { sinal }))

  function mudar(nome: string, valor: string) {
    const novos = new URLSearchParams(parametros)
    if (valor) novos.set(nome, valor)
    else novos.delete(nome)
    if (nome !== 'page') novos.delete('page')
    setParametros(novos, { replace: true })
  }

  const selecao = (nome: string, rotulo: string, itens: { id: number | string; nome: string }[]) => (
    <Campo rotulo={rotulo}>
      <select value={filtro(nome)} onChange={(e) => mudar(nome, e.target.value)}>
        <option value="">Todos</option>
        {itens.map((i) => <option key={i.id} value={i.id}>{i.nome}</option>)}
      </select>
    </Campo>
  )

  return (
    <>
      <div className="cabecalho">
        <div>
          <h1>Consultas</h1>
          <p className="apoio">Para ver o histórico de um animal, escolha-o e filtre por “Finalizada”.</p>
        </div>
        <button type="button" className="primario" onClick={() => setNovo(true)}>Nova consulta</button>
      </div>
      <form className="filtros" role="search" onSubmit={(e) => e.preventDefault()}>
        <Campo rotulo="De"><input type="date" value={filtro('de')} onChange={(e) => mudar('de', e.target.value)} /></Campo>
        <Campo rotulo="Até"><input type="date" value={filtro('ate')} onChange={(e) => mudar('ate', e.target.value)} /></Campo>
        {selecao('status', 'Status', Object.entries(ROTULOS_STATUS).map(([id, nome]) => ({ id, nome })))}
        {selecao('animalId', 'Animal', opcoes.dados?.animais ?? [])}
        {selecao('veterinarioId', 'Veterinário', opcoes.dados?.veterinarios ?? [])}
        <button type="button" onClick={() => setParametros({})}>Limpar filtros</button>
      </form>
      <Conteudo carregando={lista.carregando} erro={lista.erro} aoTentar={lista.recarregar}
        temDados={!!lista.dados} vazio={lista.dados?.content.length === 0}
        mensagemVazio={<p>Nenhuma consulta encontrada com esses filtros.</p>}>
        <p className="apoio">{lista.dados?.page.totalElements} resultado(s), da mais recente para a mais antiga</p>
        <ListaConsultas consultas={lista.dados?.content ?? []} mostrarData aoMudar={lista.recarregar} />
        <Paginacao pagina={pagina} total={lista.dados?.page.totalPages ?? 0} aoMudar={(p) => mudar('page', String(p))} />
      </Conteudo>
      {novo && <ConsultaForm aoFechar={() => setNovo(false)} aoSalvar={lista.recarregar} />}
    </>
  )
}
