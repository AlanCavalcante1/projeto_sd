import React, { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { customerApi, pixApi } from '../../api';
import { maskCurrency, parseCurrencyToNumber } from '../../utils/formatters';
import { useToast } from '../../hooks/useToast';

const PixTransfer: React.FC = () => {
  const navigate = useNavigate();
  const { addToast } = useToast();
  const [customers, setCustomers] = useState<any[]>([]);
  const [loading, setLoading] = useState(true);
  const [isProcessing, setIsProcessing] = useState(false);
  const [formData, setFormData] = useState({
    originCustomerId: '',
    destinationPixKey: '',
    amount: ''
  });
  const [alertModal, setAlertModal] = useState({ isOpen: false, title: '', message: '' });

  const showAlert = (title: string, message: string) => {
    setAlertModal({ isOpen: true, title, message });
  };

  useEffect(() => {
    customerApi.list()
      .then(res => setCustomers(res.data))
      .catch(console.error)
      .finally(() => setLoading(false));
  }, []);

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setIsProcessing(true);
    try {
      await pixApi.transfer({
        originCustomerId: Number(formData.originCustomerId),
        destinationPixKey: formData.destinationPixKey,
        amount: parseCurrencyToNumber(formData.amount)
      });
      addToast('PIX solicitado com sucesso!', 'success');
      navigate('/');
    } catch (error: any) {
      console.error(error);
      setIsProcessing(false);
      const message = error.response?.data?.message || 'Erro ao realizar transferência';
      showAlert('Erro na Transferência', message);
    }
  };

  if (loading) return (
    <div className="container" style={{ maxWidth: '600px' }}>
      <div className="skeleton" style={{ width: '250px', height: '40px', marginBottom: '2rem' }}></div>
      <div className="card skeleton" style={{ height: '400px' }}></div>
    </div>
  );

  return (
    <div className={isProcessing ? 'processing' : ''} style={{ maxWidth: '600px', margin: '0 auto' }}>
      <h1 style={{ marginBottom: '2rem' }}>Transferência PIX</h1>
      
      <form className="card" onSubmit={handleSubmit}>
        <div className="form-group">
          <label>Cliente de Origem</label>
          <select
            className="form-control"
            required
            disabled={isProcessing}
            value={formData.originCustomerId}
            onChange={e => setFormData({ ...formData, originCustomerId: e.target.value })}
          >
            <option value="">Selecione um cliente</option>
            {customers.map(c => (
              <option key={c.id} value={c.id}>{c.name} (Saldo: {new Intl.NumberFormat('pt-BR', { style: 'currency', currency: 'BRL' }).format(c.balance || 0)})</option>
            ))}
          </select>
        </div>
        
        <div className="form-group">
          <label>Chave PIX de Destino</label>
          <input
            type="text"
            className="form-control"
            required
            disabled={isProcessing}
            placeholder="CPF, Email ou Aleatória"
            value={formData.destinationPixKey}
            onChange={e => setFormData({ ...formData, destinationPixKey: e.target.value })}
          />
        </div>

        <div className="form-group">
          <label>Valor</label>
          <input
            type="text"
            className="form-control"
            required
            disabled={isProcessing}
            placeholder="0,00"
            value={formData.amount}
            onChange={e => setFormData({ ...formData, amount: maskCurrency(e.target.value) })}
          />
        </div>

        <div style={{ display: 'flex', gap: '1rem', marginTop: '2rem' }}>
          <button type="submit" className="btn btn-primary" disabled={isProcessing}>
            {isProcessing ? 'Processando...' : 'Confirmar Transferência'}
          </button>
          <button type="button" className="btn btn-outline" disabled={isProcessing} onClick={() => navigate('/')}>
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

export default PixTransfer;
