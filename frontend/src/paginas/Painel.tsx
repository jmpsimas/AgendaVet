import { useState } from 'react'
import { Link } from 'react-router'
import { listarTudo, requisitar } from '../api.ts'
import { ConsultaForm } from '../componentes/ConsultaForm.tsx'
import { Conteudo } from '../componentes/Estados.tsx'
import { ListaConsultas } from '../componentes/ListaConsultas.tsx'
import { formatarDia, hoje } from '../datas.ts'
import type { Consulta, Resumo } from '../tipos.ts'
import { useCarregar } from '../useCarregar.ts'

export function Painel() {
  const dia = hoje()
  const [novo, setNovo] = useState(false)
  const painel = useCarregar(`painel-${dia}`, async (sinal) => {
    const [resumo, consultas] = await Promise.all([
      requisitar<Resumo>(`/painel?data=${dia}`, { sinal }),
      listarTudo<Consulta>('/consultas', { de: dia, ate: dia, sort: 'inicio' }, sinal),
    ])
    return { resumo, consultas }
  })
  const r = painel.dados?.resumo
  const indicadores = [
    { rotulo: 'Consultas hoje', valor: r?.total, filtro: '' },
    { rotulo: 'Pendentes', valor: r?.pendentes, filtro: '&status=PENDENTES' },
    { rotulo: 'Finalizadas', valor: r?.finalizadas, filtro: '&status=FINALIZADA' },
    { rotulo: 'Canceladas', valor: r?.canceladas, filtro: '&status=CANCELADA' },
  ]

  return (
    <>
      <div className="cabecalho">
        <div>
          <h1>Painel</h1>
          <p className="apoio">{formatarDia(dia, { weekday: 'long', day: 'numeric', month: 'long' })}</p>
        </div>
        <button type="button" className="primario" onClick={() => setNovo(true)}>Nova consulta</button>
      </div>
      <ul className="indicadores">
        {indicadores.map((i) => (
          <li key={i.rotulo} data-destaque={i.rotulo === 'Pendentes' || undefined}>
            <Link to={`/consultas?de=${dia}&ate=${dia}${i.filtro}`}>
              <span>{i.rotulo}</span>
              <strong>{i.valor ?? '–'}</strong>
            </Link>
          </li>
        ))}
      </ul>
      <h2>Agenda de hoje</h2>
      <Conteudo carregando={painel.carregando} erro={painel.erro} aoTentar={painel.recarregar}
        temDados={!!painel.dados} vazio={painel.dados?.consultas.length === 0}
        mensagemVazio={<p>Nenhuma consulta para hoje. Veja os próximos dias na <Link to="/agenda">agenda</Link>.</p>}>
        <ListaConsultas consultas={painel.dados?.consultas ?? []} aoMudar={painel.recarregar} />
      </Conteudo>
      {novo && <ConsultaForm diaInicial={dia} aoFechar={() => setNovo(false)} aoSalvar={painel.recarregar} />}
    </>
  )
}
