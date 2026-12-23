import { Link, useSearchParams } from 'react-router'
import { consulta, listarTudo } from '../api.ts'
import { Campo, texto } from '../componentes/Formulario.tsx'
import { formatarDia, hoje } from '../datas.ts'
import type { Animal, Tutor } from '../tipos.ts'
import { useCarregar } from '../useCarregar.ts'
import { Cadastro } from './Cadastro.tsx'

export function Animais() {
  const tutorId = useSearchParams()[0].get('tutorId') ?? ''
  const tutores = useCarregar('tutores-opcoes', (sinal) => listarTudo<Tutor>('/tutores', { sort: 'nome' }, sinal))

  return (
    <Cadastro<Animal> key={tutorId} titulo="Animais" singular="animal" recurso="animais"
      filtroFixo={consulta({ tutorId })}
      extras={tutorId ? <Link className="botao" to="/animais">Mostrar todos</Link> : undefined}
      descrever={(a) => (
        <>
          <h2>{a.nome}</h2>
          <p className="apoio">
            {[a.especie, a.raca, a.dataNascimento && `nascimento ${formatarDia(a.dataNascimento)}`].filter(Boolean).join(' · ')}
          </p>
          <p className="apoio">Tutor: {a.tutorNome}</p>
          <Link to={`/consultas?animalId=${a.id}&status=FINALIZADA`}>Histórico de atendimentos</Link>
        </>
      )}
      campos={(erros, a) => (
        <>
          {tutores.erro && <p className="estado erro" role="alert">{tutores.erro.message}</p>}
          {tutores.dados ? (
            <Campo rotulo="Tutor" erro={erros.tutorId}>
              <select name="tutorId" defaultValue={a?.tutorId ?? tutorId}>
                <option value="" disabled>Selecione</option>
                {tutores.dados.map((t) => <option key={t.id} value={t.id}>{t.nome}</option>)}
              </select>
            </Campo>
          ) : <p aria-busy="true">Carregando tutores…</p>}
          <Campo rotulo="Nome" erro={erros.nome}><input name="nome" defaultValue={a?.nome} maxLength={80} /></Campo>
          <Campo rotulo="Espécie" erro={erros.especie}><input name="especie" defaultValue={a?.especie} maxLength={40} /></Campo>
          <Campo rotulo="Raça (opcional)" erro={erros.raca}><input name="raca" defaultValue={a?.raca ?? ''} maxLength={80} /></Campo>
          <Campo rotulo="Nascimento (opcional)" erro={erros.dataNascimento}>
            <input type="date" name="dataNascimento" max={hoje()} defaultValue={a?.dataNascimento ?? ''} />
          </Campo>
        </>
      )}
      corpo={(d) => ({
        tutorId: texto(d, 'tutorId') || null, nome: texto(d, 'nome'), especie: texto(d, 'especie'),
        raca: texto(d, 'raca') || null, dataNascimento: texto(d, 'dataNascimento') || null,
      })}
    />
  )
}
