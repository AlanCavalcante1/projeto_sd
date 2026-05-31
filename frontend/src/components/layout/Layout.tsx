import React from 'react';
import { NavLink, Outlet, Link } from 'react-router-dom';
import { Users, Send, Home } from 'lucide-react';

const Layout: React.FC = () => {
  return (
    <div className="layout">
      <nav className="navbar">
        <div className="nav-brand">
          <Link to="/" style={{ textDecoration: 'none' }}>
            <h1 style={{ fontSize: '1.25rem', fontWeight: 'bold', color: 'var(--primary)', margin: 0 }}>FinBank</h1>
          </Link>
        </div>
        <div className="nav-links">
          <NavLink to="/" className={({ isActive }) => isActive ? 'nav-link active' : 'nav-link'}>
            <Home size={20} style={{ verticalAlign: 'middle', marginRight: '4px' }} /> Dashboard
          </NavLink>
          <NavLink to="/customers" className={({ isActive }) => isActive ? 'nav-link active' : 'nav-link'}>
            <Users size={20} style={{ verticalAlign: 'middle', marginRight: '4px' }} /> Clientes
          </NavLink>
          <NavLink to="/pix" className={({ isActive }) => isActive ? 'nav-link active' : 'nav-link'}>
            <Send size={20} style={{ verticalAlign: 'middle', marginRight: '4px' }} /> PIX
          </NavLink>
        </div>
      </nav>
      <main className="container">
        <Outlet />
      </main>
    </div>
  );
};

export default Layout;
