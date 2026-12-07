import { NavLink, Outlet } from 'react-router-dom';

export function Layout() {
  return (
    <div className="app">
      <header className="topbar">
        <strong className="brand">SMA Recrutamento</strong>
        <nav>
          <NavLink to="/vagas">Vagas</NavLink>
          <NavLink to="/agenda">Agenda</NavLink>
        </nav>
      </header>
      <main className="content">
        <Outlet />
      </main>
    </div>
  );
}
