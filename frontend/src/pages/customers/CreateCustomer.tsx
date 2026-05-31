import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { customerApi } from '../../api';
import { maskPhone } from '../../utils/formatters';

const CreateCustomer: React.FC = () => {
  const navigate = useNavigate();
  const [formData, setFormData] = useState({
    name: '',
    email: '',
    cpf: '',
    phone: ''
  });
  const [loading, setLoading] = useState(false);
  const [alertModal, setAlertModal] = useState({ isOpen: false, title: '', message: '' });

  const showAlert = (title: string, message: string) => {
    setAlertModal({ isOpen: true, title, message });
  };

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    
    // Validação de CPF (apenas números e 11 dígitos)
    const cpfClean = formData.cpf.replace(/\D/g, '');
    if (cpfClean.length !== 11) {
      showAlert('Dados Inválidos', 'O CPF deve conter exatamente 11 dígitos.');
      return;
    }

    // Validação de Telefone (apenas números e 11 dígitos: DDD + Numero)
    const phoneClean = formData.phone.replace(/\D/g, '');
    if (phoneClean.length !== 11) {
      showAlert('Dados Inválidos', 'O telefone deve conter exatamente 11 dígitos (DDD + número).');
      return;
    }

    setLoading(true);
    try {
      await customerApi.create({
        ...formData,
        cpf: cpfClean,
        phone: phoneClean // Envia apenas os números para o backend
      });
      navigate('/customers');
    } catch (error: any) {
      console.error(error);
      const message = error.response?.data?.message || 'Erro ao criar cliente';
      showAlert('Erro no Cadastro', message);
    } finally {
      setLoading(false);
    }
  };

  const handleCpfChange = (e: React.ChangeEvent<HTMLInputElement>) => {
    const value = e.target.value.replace(/\D/g, '').slice(0, 11);
    setFormData({ ...formData, cpf: value });
  };

  const handlePhoneChange = (e: React.ChangeEvent<HTMLInputElement>) => {
    setFormData({ ...formData, phone: maskPhone(e.target.value) });
  };

  return (
    <div style={{ maxWidth: '600px', margin: '0 auto' }}>
      <h1 style={{ marginBottom: '2rem' }}>Novo Cliente</h1>
      
      <form className="card" onSubmit={handleSubmit}>
        <div className="form-group">
          <label>Nome Completo</label>
          <input
            type="text"
            className="form-control"
            required
            value={formData.name}
            onChange={e => setFormData({ ...formData, name: e.target.value })}
          />
        </div>
        
        <div className="form-group">
          <label>Email</label>
          <input
            type="email"
            className="form-control"
            required
            value={formData.email}
            onChange={e => setFormData({ ...formData, email: e.target.value })}
          />
        </div>

        <div className="form-group">
          <label>CPF (apenas 11 números)</label>
          <input
            type="text"
            className="form-control"
            required
            minLength={11}
            maxLength={11}
            placeholder="Ex: 12345678901"
            value={formData.cpf}
            onChange={handleCpfChange}
          />
        </div>

        <div className="form-group">
          <label>Telefone (DDD + número)</label>
          <input
            type="text"
            className="form-control"
            required
            placeholder="(11) 98765-4321"
            value={formData.phone}
            onChange={handlePhoneChange}
          />
        </div>

        <div style={{ display: 'flex', gap: '1rem', marginTop: '2rem' }}>
          <button type="submit" className="btn btn-primary" disabled={loading}>
            {loading ? 'Criando...' : 'Criar Cliente'}
          </button>
          <button type="button" className="btn btn-outline" onClick={() => navigate('/customers')}>
            Cancelar
          </button>
        </div>
      </form>

      {alertModal.isOpen && (
        <div className="modal-overlay">
          <div className="modal-content" style={{ borderTop: '4px solid var(--danger)' }}>
            <div className="modal-header">
              <h2 style={{ color: 'var(--danger)' }}>{alertModal.title}</h2>
            </div>
            <div style={{ marginBottom: '1.5rem' }}>
              <p>{alertModal.message}</p>
            </div>
            <div className="modal-footer">
              <button className="btn btn-primary" onClick={() => setAlertModal({ ...alertModal, isOpen: false })}>
                OK
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
};

export default CreateCustomer;
