import { useState } from 'react'
import { requisitar } from '../api.ts'
import { useAviso } from '../componentes/Avisos.tsx'
import { Campo, DialogoFormulario, texto } from '../componentes/Formulario.tsx'
import type { Especialidade, Veterinario } from '../tipos.ts'
import { useCarregar } from '../useCarregar.ts'
import { Cadastro } from './Cadastro.tsx'

export function Veterinarios() {
  const avisar = useAviso()
  const [nova, setNova] = useState(false)
  const especialidades = useCarregar('especialidades', (sinal) => requisitar<Especialidade[]>('/especialidades', { sinal }))

  return (
    <>
      <Cadastro<Veterinario> titulo="Veterinários" singular="veterinário" recurso="veterinarios"
        extras={<button type="button" onClick={() => setNova(true)}>Nova especialidade</button>}
        descrever={(v) => (
          <>
            <h2>{v.nome}</h2>
            <p className="apoio">CRMV {v.crmv}</p>
            <p className="etiquetas">{v.especialidades.map((e) => <span key={e.id}>{e.nome}</span>)}</p>
          </>
        )}
        campos={(erros, v) => (
          <>
            <Campo rotulo="Nome" erro={erros.nome}><input name="nome" defaultValue={v?.nome} maxLength={120} /></Campo>
            <Campo rotulo="CRMV" erro={erros.crmv}><input name="crmv" defaultValue={v?.crmv} maxLength={20} /></Campo>
            <fieldset aria-describedby={erros.especialidadeIds ? 'erro-especialidades' : undefined}>
              <legend>Especialidades</legend>
              {especialidades.erro && <p role="alert">{especialidades.erro.message}</p>}
              {especialidades.dados?.length === 0 && <p className="apoio">Cadastre uma especialidade antes.</p>}
              {especialidades.dados?.map((e) => (
                <label key={e.id} className="opcao">
                  <input type="checkbox" name="especialidadeIds" value={e.id}
                    defaultChecked={v?.especialidades.some((x) => x.id === e.id)} />
                  {e.nome}
                </label>
              ))}
              {erros.especialidadeIds && <small id="erro-especialidades">{erros.especialidadeIds}</small>}
            </fieldset>
          </>
        )}
        corpo={(d) => ({ nome: texto(d, 'nome'), crmv: texto(d, 'crmv'), especialidadeIds: d.getAll('especialidadeIds').map(Number) })}
      />
      {nova && (
        <DialogoFormulario titulo="Nova especialidade" rotuloEnviar="Salvar" aoFechar={() => setNova(false)}
          aoEnviar={async (d) => {
            await requisitar('/especialidades', { metodo: 'POST', corpo: { nome: texto(d, 'nome') } })
            avisar('Especialidade cadastrada.')
            especialidades.recarregar()
          }}>
          {(erros) => <Campo rotulo="Nome" erro={erros.nome}><input name="nome" maxLength={80} /></Campo>}
        </DialogoFormulario>
      )}
    </>
  )
}
