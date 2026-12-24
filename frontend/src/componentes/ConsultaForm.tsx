import { listarTudo, requisitar } from '../api.ts'
import { diaDe, hoje, horaDe, instanteDe } from '../datas.ts'
import type { Animal, Consulta, Veterinario } from '../tipos.ts'
import { useCarregar } from '../useCarregar.ts'
import { useAviso } from './Avisos.tsx'
import { Campo, DialogoFormulario, texto } from './Formulario.tsx'

interface Props {
  /** Presente no reagendamento: só data, hora e duração mudam. */
  consulta?: Consulta
  diaInicial?: string
  aoFechar: () => void
  aoSalvar: () => void
}

export function ConsultaForm({ consulta, diaInicial, aoFechar, aoSalvar }: Props) {
  const avisar = useAviso()
  const opcoes = useCarregar('opcoes-agendamento', async (sinal) => {
    if (consulta) return { animais: [], veterinarios: [] }
    const [animais, veterinarios] = await Promise.all([
      listarTudo<Animal>('/animais', { sort: 'nome' }, sinal),
      listarTudo<Veterinario>('/veterinarios', { sort: 'nome' }, sinal),
    ])
    return { animais, veterinarios }
  })

  async function enviar(dados: FormData) {
    const data = texto(dados, 'data')
    const hora = texto(dados, 'hora')
    const horario = {
      inicio: data && hora ? instanteDe(data, hora) : null,
      duracaoMinutos: Number(texto(dados, 'duracaoMinutos')),
    }
    if (consulta) {
      await requisitar(`/consultas/${consulta.id}/reagendamento`, { metodo: 'POST', corpo: horario })
    } else {
      await requisitar('/consultas', {
        metodo: 'POST',
        corpo: {
          ...horario,
          animalId: texto(dados, 'animalId') || null,
          veterinarioId: texto(dados, 'veterinarioId') || null,
          motivo: texto(dados, 'motivo'),
        },
      })
    }
    avisar(consulta ? 'Consulta reagendada.' : 'Consulta agendada.')
    aoSalvar()
  }

  const duracao = consulta ? (Date.parse(consulta.fim) - Date.parse(consulta.inicio)) / 60000 : 30

  return (
    <DialogoFormulario titulo={consulta ? `Reagendar consulta de ${consulta.animalNome}` : 'Nova consulta'}
      rotuloEnviar={consulta ? 'Reagendar' : 'Agendar'} aoFechar={aoFechar} aoEnviar={enviar}>
      {(erros) => (
        <>
          {!consulta && opcoes.erro && <p className="estado erro" role="alert">{opcoes.erro.message}</p>}
          {!consulta && !opcoes.dados && !opcoes.erro && <p aria-busy="true">Carregando opções…</p>}
          {!consulta && opcoes.dados && (
            <>
              <Campo rotulo="Animal" erro={erros.animalId}>
                <select name="animalId" defaultValue="" autoFocus>
                  <option value="" disabled>Selecione</option>
                  {opcoes.dados.animais.map((a) => <option key={a.id} value={a.id}>{a.nome} ({a.tutorNome})</option>)}
                </select>
              </Campo>
              <Campo rotulo="Veterinário" erro={erros.veterinarioId}>
                <select name="veterinarioId" defaultValue="">
                  <option value="" disabled>Selecione</option>
                  {opcoes.dados.veterinarios.map((v) => <option key={v.id} value={v.id}>{v.nome}</option>)}
                </select>
              </Campo>
            </>
          )}
          <div className="linha-campos">
            <Campo rotulo="Data" erro={erros.inicio}>
              <input type="date" name="data" min={hoje()}
                defaultValue={consulta ? diaDe(consulta.inicio) : diaInicial && diaInicial >= hoje() ? diaInicial : ''} />
            </Campo>
            <Campo rotulo="Hora">
              <input type="time" name="hora" defaultValue={consulta ? horaDe(consulta.inicio) : ''} />
            </Campo>
            <Campo rotulo="Duração (min)" erro={erros.duracaoMinutos}>
              <input type="number" name="duracaoMinutos" min={10} max={240} step={5} defaultValue={duracao} />
            </Campo>
          </div>
          {!consulta && (
            <Campo rotulo="Motivo" erro={erros.motivo}>
              <input name="motivo" maxLength={255} />
            </Campo>
          )}
        </>
      )}
    </DialogoFormulario>
  )
}
