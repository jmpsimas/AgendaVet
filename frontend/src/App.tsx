import { useEffect, useState } from 'react'
import { Link, NavLink, Route, Routes, useLocation } from 'react-router'
import { Agenda } from './paginas/Agenda.tsx'
import { Animais } from './paginas/Animais.tsx'
import { Consultas } from './paginas/Consultas.tsx'
import { Painel } from './paginas/Painel.tsx'
import { Tutores } from './paginas/Tutores.tsx'
import { Veterinarios } from './paginas/Veterinarios.tsx'

const PAGINAS = [
  { caminho: '/', nome: 'Painel', elemento: <Painel /> },
  { caminho: '/agenda', nome: 'Agenda', elemento: <Agenda /> },
  { caminho: '/consultas', nome: 'Consultas', elemento: <Consultas /> },
  { caminho: '/tutores', nome: 'Tutores', elemento: <Tutores /> },
  { caminho: '/animais', nome: 'Animais', elemento: <Animais /> },
  { caminho: '/veterinarios', nome: 'Veterinários', elemento: <Veterinarios /> },
]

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
          <img src="/favicon.svg" alt="" width="32" height="32" />
          AgendaVet
        </Link>
        <button type="button" className="botao-menu" aria-expanded={menuAberto} aria-controls="menu"
          onClick={() => setMenuAberto(!menuAberto)}>
          Menu
        </button>
        <nav id="menu" aria-label="Principal" data-aberto={menuAberto}>
          {PAGINAS.map((p) => (
            <NavLink key={p.caminho} to={p.caminho} end={p.caminho === '/'}>{p.nome}</NavLink>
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
