import { useState } from 'react'
import { requisitar } from '../api.ts'
import { diaDe, formatarDia, horaDe } from '../datas.ts'
import { ROTULOS_STATUS, type Consulta, type Status } from '../tipos.ts'
import { useAviso } from './Avisos.tsx'
import { ConsultaForm } from './ConsultaForm.tsx'
import { Campo, DialogoFormulario, texto } from './Formulario.tsx'

export type Acao = 'confirmar' | 'iniciar' | 'finalizar' | 'reagendar' | 'cancelar'

/** Espelha as transições aceitas pela API, que continua sendo quem valida. */
export const ACOES: Record<Status, Acao[]> = {
  AGENDADA: ['confirmar', 'reagendar', 'cancelar'],
  CONFIRMADA: ['iniciar', 'reagendar', 'cancelar'],
  EM_ATENDIMENTO: ['finalizar'],
  FINALIZADA: [],
  CANCELADA: [],
}

const ROTULOS: Record<Acao, string> = {
  confirmar: 'Confirmar', iniciar: 'Iniciar atendimento', finalizar: 'Finalizar',
  reagendar: 'Reagendar', cancelar: 'Cancelar consulta',
}

export function ListaConsultas({ consultas, agruparPorDia, aoMudar }: {
  consultas: Consulta[]; agruparPorDia?: boolean; aoMudar: () => void
}) {
  const avisar = useAviso()
  const [aberta, setAberta] = useState<{ acao: Acao; consulta: Consulta }>()
  const [ocupada, setOcupada] = useState<number>()
  const [erro, setErro] = useState<{ id: number; mensagem: string }>()

  async function agir(acao: Acao, consulta: Consulta) {
    setErro(undefined)
    if (acao !== 'confirmar' && acao !== 'iniciar') {
      setAberta({ acao, consulta })
      return
    }
    setOcupada(consulta.id)
    try {
      await requisitar(`/consultas/${consulta.id}/${acao === 'confirmar' ? 'confirmacao' : 'inicio'}`, { metodo: 'POST' })
      avisar(acao === 'confirmar' ? 'Consulta confirmada.' : 'Atendimento iniciado.')
      aoMudar()
    } catch (e) {
      setErro({ id: consulta.id, mensagem: (e as Error).message })
    } finally {
      setOcupada(undefined)
    }
  }

  const fechar = () => setAberta(undefined)

  const porDia = Map.groupBy(consultas, (c) => (agruparPorDia ? diaDe(c.inicio) : ''))

  return (
    <div className="lista">
      {[...porDia].map(([dia, doDia]) => (
        <section key={dia} className="grupo">
          {dia && <h3 className="dia-grupo">{formatarDia(dia, { weekday: 'long', day: 'numeric', month: 'long', year: 'numeric' })}</h3>}
          <ul className="consultas">
            {doDia.map((c) => (
              <li key={c.id} data-status={c.status}>
                <p className="horario">
                  <strong>{horaDe(c.inicio)}</strong>
                  <span>{horaDe(c.fim)}</span>
                </p>
                <div className="paciente">
                  <h4>{c.animalNome}</h4>
                  <p>{c.tutorNome}</p>
                </div>
                <div className="assunto">
                  <p>{c.motivo}</p>
                  <p>{c.veterinarioNome}</p>
                </div>
                <p className="selo">{ROTULOS_STATUS[c.status]}</p>
                {ACOES[c.status].length > 0 && (
                  <div className="acoes">
                    {ACOES[c.status].map((acao) => (
                      <button key={acao} type="button" disabled={ocupada === c.id} data-acao={acao}
                        aria-label={`${ROTULOS[acao]}: ${c.animalNome}, ${horaDe(c.inicio)}`}
                        onClick={() => agir(acao, c)}>
                        {ROTULOS[acao]}
                      </button>
                    ))}
                  </div>
                )}
                {c.anotacoes && <p className="nota"><b>Atendimento:</b> {c.anotacoes}</p>}
                {c.motivoCancelamento && <p className="nota"><b>Cancelamento:</b> {c.motivoCancelamento}</p>}
                {erro?.id === c.id && <p className="estado erro" role="alert">{erro.mensagem}</p>}
              </li>
            ))}
          </ul>
        </section>
      ))}

      {aberta?.acao === 'reagendar' && <ConsultaForm consulta={aberta.consulta} aoFechar={fechar} aoSalvar={aoMudar} />}
      {aberta?.acao === 'cancelar' && (
        <DialogoFormulario titulo={`Cancelar consulta de ${aberta.consulta.animalNome}`} rotuloEnviar="Confirmar cancelamento"
          aoFechar={fechar} aoEnviar={async (dados) => {
            await requisitar(`/consultas/${aberta.consulta.id}/cancelamento`, { metodo: 'POST', corpo: { motivo: texto(dados, 'motivo') } })
            avisar('Consulta cancelada.')
            aoMudar()
          }}>
          {(erros) => <Campo rotulo="Motivo do cancelamento" erro={erros.motivo}><input name="motivo" maxLength={255} /></Campo>}
        </DialogoFormulario>
      )}
      {aberta?.acao === 'finalizar' && (
        <DialogoFormulario titulo={`Finalizar atendimento de ${aberta.consulta.animalNome}`} rotuloEnviar="Finalizar atendimento"
          aoFechar={fechar} aoEnviar={async (dados) => {
            await requisitar(`/consultas/${aberta.consulta.id}/finalizacao`, { metodo: 'POST', corpo: { anotacoes: texto(dados, 'anotacoes') } })
            avisar('Atendimento finalizado.')
            aoMudar()
          }}>
          {(erros) => <Campo rotulo="Anotações do atendimento" erro={erros.anotacoes}><textarea name="anotacoes" rows={5} maxLength={2000} /></Campo>}
        </DialogoFormulario>
      )}
    </div>
  )
}
