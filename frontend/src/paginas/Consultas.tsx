import { useState } from 'react'
import { useSearchParams } from 'react-router'
import { consulta, listarTudo, requisitar } from '../api.ts'
import { ConsultaForm } from '../componentes/ConsultaForm.tsx'
import { Conteudo, Paginacao } from '../componentes/Estados.tsx'
import { Campo } from '../componentes/Formulario.tsx'
import { ListaConsultas } from '../componentes/ListaConsultas.tsx'
import { ROTULOS_STATUS, type Animal, type Consulta, type Pagina, type Veterinario } from '../tipos.ts'
import { useCarregar } from '../useCarregar.ts'

const STATUS = [['', 'Todas'], ['PENDENTES', 'Pendentes'], ...Object.entries(ROTULOS_STATUS)]

export function Consultas() {
  // Os filtros ficam no endereço: dá para voltar, recarregar e compartilhar a busca.
  const [parametros, setParametros] = useSearchParams()
  const [novo, setNovo] = useState(false)
  const [maisFiltros, setMaisFiltros] = useState(false)
  const filtro = (nome: string) => parametros.get(nome) ?? ''
  const pagina = Number(filtro('page'))

  const opcoes = useCarregar('filtros-consultas', async (sinal) => ({
    animais: await listarTudo<Animal>('/animais', { sort: 'nome' }, sinal),
    veterinarios: await listarTudo<Veterinario>('/veterinarios', { sort: 'nome' }, sinal),
  }))
  const ativos = ['de', 'ate', 'animalId', 'veterinarioId'].filter((n) => filtro(n)).length
  const busca = consulta({
    de: filtro('de'), ate: filtro('ate'),
    // "Pendentes" agrupa vários status e tem parâmetro próprio na API.
    status: filtro('status') === 'PENDENTES' ? '' : filtro('status'),
    pendentes: filtro('status') === 'PENDENTES' ? 'true' : '',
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
          <p className="apoio" role="status">
            {lista.dados ? `${lista.dados.page.totalElements} resultado(s), da mais recente para a mais antiga` : 'Buscando…'}
          </p>
        </div>
        <button type="button" className="primario" onClick={() => setNovo(true)}>Nova consulta</button>
      </div>
      <form className="painel-filtros" role="search" onSubmit={(e) => e.preventDefault()}>
        <fieldset className="segmentos">
          <legend className="oculto">Status</legend>
          {STATUS.map(([valor, rotulo]) => (
            <label key={valor}>
              <input type="radio" name="status" checked={filtro('status') === valor} onChange={() => mudar('status', valor)} />
              <span>{rotulo}</span>
            </label>
          ))}
        </fieldset>
        <button type="button" className="mais-filtros" aria-expanded={maisFiltros} aria-controls="filtros-extras"
          onClick={() => setMaisFiltros(!maisFiltros)}>
          Período, animal e veterinário{ativos > 0 && ` (${ativos})`}
        </button>
        <div id="filtros-extras" className="filtros" data-aberto={maisFiltros}>
          <Campo rotulo="De"><input type="date" value={filtro('de')} onChange={(e) => mudar('de', e.target.value)} /></Campo>
          <Campo rotulo="Até"><input type="date" value={filtro('ate')} onChange={(e) => mudar('ate', e.target.value)} /></Campo>
          {selecao('animalId', 'Animal', opcoes.dados?.animais ?? [])}
          {selecao('veterinarioId', 'Veterinário', opcoes.dados?.veterinarios ?? [])}
          <button type="button" className="discreto" disabled={parametros.size === 0} onClick={() => setParametros({})}>Limpar filtros</button>
        </div>
      </form>
      <Conteudo carregando={lista.carregando} erro={lista.erro} aoTentar={lista.recarregar}
        temDados={!!lista.dados} vazio={lista.dados?.content.length === 0}
        mensagemVazio={<p>Nenhuma consulta encontrada com esses filtros.</p>}>
        <h2 className="oculto">Resultados</h2>
        <ListaConsultas consultas={lista.dados?.content ?? []} agruparPorDia aoMudar={lista.recarregar} />
        <Paginacao pagina={pagina} total={lista.dados?.page.totalPages ?? 0} aoMudar={(p) => mudar('page', String(p))} />
      </Conteudo>
      {novo && <ConsultaForm aoFechar={() => setNovo(false)} aoSalvar={lista.recarregar} />}
    </>
  )
}
