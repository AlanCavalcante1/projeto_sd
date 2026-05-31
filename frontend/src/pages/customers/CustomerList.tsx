import React, { useEffect, useState } from 'react';
import { customerApi } from '../../api';
import { Link } from 'react-router-dom';
import { Plus, Eye } from 'lucide-react';

const CustomerList: React.FC = () => {
  const [customers, setCustomers] = useState<any[]>([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    customerApi.list()
      .then(res => setCustomers(res.data))
      .catch(console.error)
      .finally(() => {
        // Delay opcional para mostrar o skeleton se o backend for rápido demais
        setTimeout(() => setLoading(false), 500);
      });
  }, []);

  return (
    <div>
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '2rem' }}>
        <h1>Clientes</h1>
        <Link to="/customers/create" className="btn btn-primary">
          <Plus size={20} style={{ verticalAlign: 'middle', marginRight: '4px' }} /> Novo Cliente
        </Link>
      </div>

      <div className="card" style={{ padding: 0, overflow: 'hidden' }}>
        <table className="table">
          <thead>
            <tr>
              <th>Nome</th>
              <th>CPF</th>
              <th>Saldo</th>
              <th>Chave PIX</th>
              <th>Ações</th>
            </tr>
          </thead>
          <tbody>
            {loading ? (
              [1, 2, 3, 4, 5].map(i => (
                <tr key={i}>
                  <td><div className="skeleton" style={{ width: '150px', height: '20px' }}></div></td>
                  <td><div className="skeleton" style={{ width: '100px', height: '20px' }}></div></td>
                  <td><div className="skeleton" style={{ width: '80px', height: '20px' }}></div></td>
                  <td><div className="skeleton" style={{ width: '120px', height: '20px' }}></div></td>
                  <td><div className="skeleton" style={{ width: '32px', height: '32px' }}></div></td>
                </tr>
              ))
            ) : (
              customers.map(customer => (
                <tr key={customer.id}>
                  <td>{customer.name}</td>
                  <td>{customer.cpf}</td>
                  <td>
                    {new Intl.NumberFormat('pt-BR', { style: 'currency', currency: 'BRL' }).format(customer.balance || 0)}
                  </td>
                  <td>{customer.pixKey || <span style={{ color: 'var(--text-muted)', fontStyle: 'italic' }}>Não cadastrada</span>}</td>
                  <td>
                    <Link to={`/customers/${customer.id}`} className="btn btn-outline" style={{ padding: '0.25rem 0.5rem' }}>
                      <Eye size={16} />
                    </Link>
                  </td>
                </tr>
              ))
            )}
            {!loading && customers.length === 0 && (
              <tr>
                <td colSpan={5} style={{ textAlign: 'center', padding: '2rem', color: 'var(--text-muted)' }}>
                  Nenhum cliente cadastrado.
                </td>
              </tr>
            )}
          </tbody>
        </table>
      </div>
    </div>
  );
};

export default CustomerList;
