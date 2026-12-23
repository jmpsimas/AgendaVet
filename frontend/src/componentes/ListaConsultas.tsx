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

export function ListaConsultas({ consultas, mostrarData, aoMudar }: {
  consultas: Consulta[]; mostrarData?: boolean; aoMudar: () => void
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

  return (
    <>
      <ul className="consultas">
        {consultas.map((c) => (
          <li key={c.id} data-status={c.status}>
            <p className="horario">
              <strong>{horaDe(c.inicio)}</strong>
              <span>até {horaDe(c.fim)}</span>
              {mostrarData && <span>{formatarDia(diaDe(c.inicio))}</span>}
            </p>
            <div className="detalhes">
              <h3>{c.animalNome} <span className="selo">{ROTULOS_STATUS[c.status]}</span></h3>
              <p>{c.motivo}</p>
              <p className="apoio">Tutor: {c.tutorNome} · Com {c.veterinarioNome}</p>
              {c.anotacoes && <p className="nota">Atendimento: {c.anotacoes}</p>}
              {c.motivoCancelamento && <p className="nota">Cancelamento: {c.motivoCancelamento}</p>}
              {erro?.id === c.id && <p className="estado erro" role="alert">{erro.mensagem}</p>}
              {ACOES[c.status].length > 0 && (
                <div className="acoes">
                  {ACOES[c.status].map((acao) => (
                    <button key={acao} type="button" disabled={ocupada === c.id}
                      className={acao === 'cancelar' ? 'perigo' : undefined}
                      aria-label={`${ROTULOS[acao]}: ${c.animalNome}, ${horaDe(c.inicio)}`}
                      onClick={() => agir(acao, c)}>
                      {ROTULOS[acao]}
                    </button>
                  ))}
                </div>
              )}
            </div>
          </li>
        ))}
      </ul>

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
    </>
  )
}
