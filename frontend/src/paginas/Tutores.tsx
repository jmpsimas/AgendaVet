import { Link } from 'react-router'
import { Campo, texto } from '../componentes/Formulario.tsx'
import type { Tutor } from '../tipos.ts'
import { Cadastro } from './Cadastro.tsx'

export function Tutores() {
  return (
    <Cadastro<Tutor> titulo="Tutores" singular="tutor" recurso="tutores"
      descrever={(t) => (
        <>
          <h2>{t.nome}</h2>
          <p className="apoio">{t.email} · {t.telefone}</p>
          <Link to={`/animais?tutorId=${t.id}`}>Ver animais</Link>
        </>
      )}
      campos={(erros, t) => (
        <>
          <Campo rotulo="Nome" erro={erros.nome}><input name="nome" defaultValue={t?.nome} maxLength={120} autoComplete="off" /></Campo>
          <Campo rotulo="E-mail" erro={erros.email}><input type="email" name="email" defaultValue={t?.email} maxLength={160} autoComplete="off" /></Campo>
          <Campo rotulo="Telefone" erro={erros.telefone}><input type="tel" name="telefone" defaultValue={t?.telefone} maxLength={20} autoComplete="off" /></Campo>
        </>
      )}
      corpo={(d) => ({ nome: texto(d, 'nome'), email: texto(d, 'email'), telefone: texto(d, 'telefone') })}
    />
  )
}
