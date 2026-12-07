import { NavLink, Outlet } from 'react-router-dom'

const LINKS = [
  { to: '/', label: 'Enviar currículos', end: true },
  { to: '/curriculos', label: 'Currículos e análises' },
  { to: '/agendamentos', label: 'Agendamentos' },
  { to: '/comunicacoes', label: 'Comunicações' },
]

export function Layout() {
  return (
    <div className="app">
      <header className="topbar">
        <div className="brand">
          <img src="/favicon.svg" alt="" width={28} height={28} />
          <div>
            <strong>SMA Recrutamento</strong>
            <span>Portal do RH</span>
          </div>
        </div>
        <nav>
          {LINKS.map((link) => (
            <NavLink key={link.to} to={link.to} end={link.end} className={({ isActive }) => (isActive ? 'active' : '')}>
              {link.label}
            </NavLink>
          ))}
        </nav>
      </header>
      <main className="content">
        <Outlet />
      </main>
    </div>
  )
}
