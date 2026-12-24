import { useEffect, useState } from 'react'
import { Link, NavLink, Route, Routes, useLocation } from 'react-router'
import { Icone, type NomeIcone } from './componentes/Icone.tsx'
import { Agenda } from './paginas/Agenda.tsx'
import { Animais } from './paginas/Animais.tsx'
import { Consultas } from './paginas/Consultas.tsx'
import { Painel } from './paginas/Painel.tsx'
import { Tutores } from './paginas/Tutores.tsx'
import { Veterinarios } from './paginas/Veterinarios.tsx'

interface Pagina { caminho: string; nome: string; icone: NomeIcone; elemento: React.ReactNode }

const GRUPOS: { titulo: string; paginas: Pagina[] }[] = [
  {
    titulo: 'Atendimento',
    paginas: [
      { caminho: '/', nome: 'Painel', icone: 'painel', elemento: <Painel /> },
      { caminho: '/agenda', nome: 'Agenda', icone: 'agenda', elemento: <Agenda /> },
      { caminho: '/consultas', nome: 'Consultas', icone: 'consultas', elemento: <Consultas /> },
    ],
  },
  {
    titulo: 'Cadastros',
    paginas: [
      { caminho: '/tutores', nome: 'Tutores', icone: 'tutores', elemento: <Tutores /> },
      { caminho: '/animais', nome: 'Animais', icone: 'animais', elemento: <Animais /> },
      { caminho: '/veterinarios', nome: 'Veterinários', icone: 'veterinarios', elemento: <Veterinarios /> },
    ],
  },
]
const PAGINAS = GRUPOS.flatMap((g) => g.paginas)

export function App() {
  const [menuAberto, setMenuAberto] = useState(false)
  const { pathname } = useLocation()

  useEffect(() => {
    setMenuAberto(false)
    const pagina = PAGINAS.find((p) => p.caminho === pathname)
    document.title = pagina ? `${pagina.nome} · AgendaVet` : 'AgendaVet'
  }, [pathname])

  return (
    <div className="estrutura">
      <a className="pular" href="#conteudo">Pular para o conteúdo</a>
      <header className="lateral">
        <Link to="/" className="marca">
          <img src="/favicon.svg" alt="" width="34" height="34" />
          <span>AgendaVet<small>Gestão veterinária</small></span>
        </Link>
        <button type="button" className="botao-menu" aria-expanded={menuAberto} aria-controls="menu"
          onClick={() => setMenuAberto(!menuAberto)}>
          Menu
        </button>
        <nav id="menu" aria-label="Principal" data-aberto={menuAberto}>
          {GRUPOS.map((g) => (
            <div key={g.titulo} role="group" aria-label={g.titulo}>
              <p aria-hidden="true">{g.titulo}</p>
              {g.paginas.map((p) => (
                <NavLink key={p.caminho} to={p.caminho} end={p.caminho === '/'}>
                  <Icone nome={p.icone} />{p.nome}
                </NavLink>
              ))}
            </div>
          ))}
        </nav>
      </header>
      <main id="conteudo">
        <Routes>
          {PAGINAS.map((p) => <Route key={p.caminho} path={p.caminho} element={p.elemento} />)}
          <Route path="*" element={<><h1>Página não encontrada</h1><p><Link to="/">Voltar ao painel</Link></p></>} />
        </Routes>
      </main>
    </div>
  )
}
