import React, { useEffect, useState } from 'react';
import { customerApi } from '../api';
import { Users, Banknote } from 'lucide-react';
import { Link } from 'react-router-dom';

const Dashboard: React.FC = () => {
  const [stats, setStats] = useState({ customers: 0, totalBalance: 0 });

  useEffect(() => {
    customerApi.list().then((res: any) => {
      const customers = res.data;
      const totalBalance = customers.reduce((acc: number, curr: any) => acc + (curr.balance || 0), 0);
      setStats({ customers: customers.length, totalBalance });
    }).catch(console.error);
  }, []);

  return (
    <div>
      <h1 style={{ marginBottom: '2rem' }}>Dashboard</h1>
      
      <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(300px, 1fr))', gap: '1.5rem' }}>
        <div className="card" style={{ display: 'flex', alignItems: 'center', gap: '1rem' }}>
          <div style={{ background: '#dbeafe', padding: '1rem', borderRadius: '0.5rem', color: 'var(--primary)' }}>
            <Users size={32} />
          </div>
          <div>
            <p style={{ color: 'var(--text-muted)', fontSize: '0.875rem' }}>Total de Clientes</p>
            <p style={{ fontSize: '1.5rem', fontWeight: 'bold' }}>{stats.customers}</p>
          </div>
        </div>

        <div className="card" style={{ display: 'flex', alignItems: 'center', gap: '1rem' }}>
          <div style={{ background: '#dcfce7', padding: '1rem', borderRadius: '0.5rem', color: 'var(--success)' }}>
            <Banknote size={32} />
          </div>
          <div>
            <p style={{ color: 'var(--text-muted)', fontSize: '0.875rem' }}>Saldo Total em Custódia</p>
            <p style={{ fontSize: '1.5rem', fontWeight: 'bold' }}>
              {new Intl.NumberFormat('pt-BR', { style: 'currency', currency: 'BRL' }).format(stats.totalBalance)}
            </p>
          </div>
        </div>
      </div>

      <div style={{ marginTop: '3rem' }}>
        <h2>Ações Rápidas</h2>
        <div style={{ display: 'flex', gap: '1rem', marginTop: '1rem' }}>
          <Link to="/customers/create" className="btn btn-primary">Novo Cliente</Link>
          <Link to="/pix" className="btn btn-outline">Realizar PIX</Link>
        </div>
      </div>
    </div>
  );
};

export default Dashboard;
