import { useState } from 'react'
import { listarTudo } from '../api.ts'
import { ConsultaForm } from '../componentes/ConsultaForm.tsx'
import { Conteudo } from '../componentes/Estados.tsx'
import { Campo } from '../componentes/Formulario.tsx'
import { ListaConsultas } from '../componentes/ListaConsultas.tsx'
import { diaDe, formatarDia, gradeDoMes, hoje, horaDe, somarMeses } from '../datas.ts'
import type { Consulta, Veterinario } from '../tipos.ts'
import { useCarregar } from '../useCarregar.ts'

const SEMANA = ['Dom', 'Seg', 'Ter', 'Qua', 'Qui', 'Sex', 'Sáb']

export function Agenda() {
  const [dia, setDia] = useState(hoje)
  const [veterinarioId, setVeterinarioId] = useState('')
  const [novo, setNovo] = useState(false)
  const mes = dia.slice(0, 7)
  const grade = gradeDoMes(mes)
  const dias = grade.filter((d) => d !== null)

  const veterinarios = useCarregar('veterinarios-filtro', (sinal) => listarTudo<Veterinario>('/veterinarios', { sort: 'nome' }, sinal))
  const agenda = useCarregar(`agenda-${mes}-${veterinarioId}`, (sinal) =>
    listarTudo<Consulta>('/consultas', { de: dias[0], ate: dias.at(-1), veterinarioId, sort: 'inicio' }, sinal))

  const porDia = Map.groupBy(agenda.dados ?? [], (c) => diaDe(c.inicio))
  const doDia = porDia.get(dia) ?? []
  const irPara = (m: string) => setDia(m === hoje().slice(0, 7) ? hoje() : `${m}-01`)

  return (
    <>
      <div className="cabecalho">
        <h1>Agenda</h1>
        <button type="button" className="primario" onClick={() => setNovo(true)}>Nova consulta</button>
      </div>
      <div className="barra">
        <div className="navegacao-mes">
          <button type="button" aria-label="Mês anterior" onClick={() => irPara(somarMeses(mes, -1))}>‹</button>
          <h2 aria-live="polite">{formatarDia(`${mes}-01`, { month: 'long', year: 'numeric' })}</h2>
          <button type="button" aria-label="Próximo mês" onClick={() => irPara(somarMeses(mes, 1))}>›</button>
          <button type="button" onClick={() => setDia(hoje())}>Hoje</button>
        </div>
        <Campo rotulo="Veterinário">
          <select value={veterinarioId} onChange={(e) => setVeterinarioId(e.target.value)}>
            <option value="">Todos</option>
            {veterinarios.dados?.map((v) => <option key={v.id} value={v.id}>{v.nome}</option>)}
          </select>
        </Campo>
      </div>

      <div className="agenda">
        <div className="calendario">
          {SEMANA.map((s) => <span key={s} className="semana" aria-hidden="true">{s}</span>)}
          {grade.map((d, i) => {
            if (!d) return <span key={`vazio-${i}`} />
            const itens = (porDia.get(d) ?? []).filter((c) => c.status !== 'CANCELADA')
            return (
              <button key={d} type="button" className="dia" aria-pressed={d === dia}
                aria-current={d === hoje() ? 'date' : undefined}
                aria-label={`${formatarDia(d, { day: 'numeric', month: 'long' })}, ${itens.length} ${itens.length === 1 ? 'consulta' : 'consultas'}`}
                onClick={() => setDia(d)}>
                <span>{Number(d.slice(8))}</span>
                {itens.slice(0, 2).map((c) => <small key={c.id} data-status={c.status}>{horaDe(c.inicio)} {c.animalNome}</small>)}
                {itens.length > 2 && <small>+{itens.length - 2}</small>}
                {itens.length > 0 && <b>{itens.length}</b>}
              </button>
            )
          })}
          {Array.from({ length: (7 - (grade.length % 7)) % 7 }, (_, i) => <span key={`fim-${i}`} />)}
        </div>
        <section aria-labelledby="titulo-dia">
          <h2 id="titulo-dia">{formatarDia(dia, { weekday: 'long', day: 'numeric', month: 'long' })}</h2>
          <Conteudo carregando={agenda.carregando} erro={agenda.erro} aoTentar={agenda.recarregar}
            temDados={!!agenda.dados} vazio={doDia.length === 0} mensagemVazio={<p>Nenhuma consulta neste dia.</p>}>
            <ListaConsultas consultas={doDia} aoMudar={agenda.recarregar} />
          </Conteudo>
        </section>
      </div>
      {novo && <ConsultaForm diaInicial={dia} aoFechar={() => setNovo(false)} aoSalvar={agenda.recarregar} />}
    </>
  )
}
