import React, { useEffect, useState } from 'react';
import { useParams } from 'react-router-dom';
import { customerApi, cardApi, invoiceApi } from '../../api';
import { CreditCard, Banknote, FileText } from 'lucide-react';
import { maskCurrency, parseCurrencyToNumber } from '../../utils/formatters';
import { useToast } from '../../hooks/useToast';

const CustomerDetails: React.FC = () => {
  const { id } = useParams<{ id: string }>();
  const { addToast } = useToast();
  const [customer, setCustomer] = useState<any>(null);
  const [cardDetails, setCardDetails] = useState<any>(null);
  const [invoices, setInvoices] = useState<any[]>([]);
  const [loading, setLoading] = useState(true);
  const [isProcessing, setIsProcessing] = useState(false);
  const [depositAmount, setDepositAmount] = useState('');
  const [pixKey, setPixKey] = useState('');
  const [isLimitModalOpen, setIsLimitModalOpen] = useState(false);
  const [newLimitAmount, setNewLimitAmount] = useState('');
  const [isPurchaseModalOpen, setIsPurchaseModalOpen] = useState(false);
  const [purchaseAmount, setPurchaseAmount] = useState('');
  const [purchaseDescription, setPurchaseDescription] = useState('');
  const [isPayModalOpen, setIsPayModalOpen] = useState(false);
  const [isCloseInvoiceModalOpen, setIsCloseInvoiceModalOpen] = useState(false);
  const [alertModal, setAlertModal] = useState({ isOpen: false, title: '', message: '', type: 'error' as 'success' | 'error' });

  const showAlert = (title: string, message: string, type: 'success' | 'error' = 'error') => {
    setAlertModal({ isOpen: true, title, message, type });
  };

  const fetchData = async (quiet = false) => {
    if (!id) return;
    if (!quiet) setLoading(true);
    try {
      const [custRes, cardRes, invRes] = await Promise.all([
        customerApi.get(id),
        cardApi.getByCustomer(id).catch(() => ({ data: null })),
        invoiceApi.getByCustomer(id).catch(() => ({ data: [] }))
      ]);
      setCustomer(custRes.data);
      setCardDetails(cardRes.data);
      setInvoices(invRes.data);
      setPixKey(custRes.data.pixKey || '');
    } catch (error) {
      console.error(error);
    } finally {
      setLoading(false);
      setIsProcessing(false);
    }
  };

  useEffect(() => {
    fetchData();
  }, [id]);

  const handleDeposit = async () => {
    if (!id) return;
    const amount = parseCurrencyToNumber(depositAmount);
    if (amount <= 0) {
      showAlert('Valor Inválido', 'O valor do depósito deve ser maior que zero.');
      return;
    }
    setIsProcessing(true);
    try {
      await customerApi.deposit(Number(id), amount);
      setDepositAmount('');
      addToast('Depósito solicitado!', 'success');
      setTimeout(() => fetchData(true), 2000);
    } catch (error) {
      setIsProcessing(false);
      showAlert('Erro', 'Erro ao realizar depósito');
    }
  };

  const handleUpdatePixKey = async () => {
    if (!id) return;
    try {
      await customerApi.updatePixKey(Number(id), pixKey);
      fetchData(true);
      addToast('Chave PIX atualizada!', 'success');
    } catch (error) {
      showAlert('Erro', 'Erro ao atualizar chave PIX');
    }
  };

  const handleActivateCard = async () => {
    if (!id) return;
    try {
      await cardApi.activate(Number(id));
      fetchData(true);
      addToast('Cartão ativado!', 'success');
    } catch (error) {
      showAlert('Erro', 'Erro ao ativar cartão');
    }
  };

  const handleDeactivateCard = async () => {
    if (!id) return;
    try {
      await cardApi.deactivate(Number(id));
      fetchData(true);
      addToast('Cartão desativado.', 'info');
    } catch (error: any) {
      showAlert('Erro', error.response?.data?.message || 'Erro ao desativar cartão');
    }
  };

  const handleLoadCard = () => {
    setNewLimitAmount('');
    setIsLimitModalOpen(true);
  };

  const handleConfirmLimit = async () => {
    if (!id) return;
    const amount = parseCurrencyToNumber(newLimitAmount);
    if (amount <= 0) {
      showAlert('Valor Inválido', 'O valor para aumentar o limite deve ser maior que zero.');
      return;
    }
    setIsProcessing(true);
    try {
      await cardApi.loadBalance(Number(id), amount);
      setIsLimitModalOpen(false);
      addToast('Solicitação de carga enviada!', 'success');
      setTimeout(() => fetchData(true), 2000);
    } catch (error: any) {
      setIsProcessing(false);
      const message = error.response?.data?.message || 'Erro ao carregar cartão';
      showAlert('Erro', message);
    }
  };

  const handlePurchase = () => {
    setPurchaseAmount('');
    setPurchaseDescription('');
    setIsPurchaseModalOpen(true);
  };

  const handleConfirmPurchase = async () => {
    if (!id || !purchaseAmount || !purchaseDescription) return;
    try {
      const amount = parseCurrencyToNumber(purchaseAmount);
      
      if (amount <= 0) {
        showAlert('Valor Inválido', 'O valor da compra deve ser maior que zero.');
        return;
      }

      await invoiceApi.purchase({ 
        customerId: Number(id), 
        amount, 
        description: purchaseDescription 
      });
      setIsPurchaseModalOpen(false);
      fetchData(true);
      addToast('Compra realizada!', 'success');
    } catch (error: any) {
      const message = error.response?.data?.message || 'Erro ao realizar compra. Verifique o limite.';
      showAlert('Cartão Negado', message);
    }
  };

  const handleCloseInvoice = () => {
    setIsCloseInvoiceModalOpen(true);
  };

  const handleConfirmCloseInvoice = async () => {
    if (!id) return;
    try {
      await invoiceApi.closeInvoice(Number(id));
      setIsCloseInvoiceModalOpen(false);
      fetchData(true);
      addToast('Fatura fechada!', 'success');
    } catch (error: any) {
      showAlert('Erro', error.response?.data?.message || 'Erro ao fechar fatura');
    }
  };

  const handlePayInvoice = async (method: 'BANK_BALANCE' | 'CARD_DEPOSIT') => {
    if (!id) return;
    setIsProcessing(true);
    try {
      await invoiceApi.payInvoice(Number(id), method);
      setIsPayModalOpen(false);
      addToast('Pagamento em processamento!', 'success');
      setTimeout(() => fetchData(true), 2000);
    } catch (error: any) {
      setIsProcessing(false);
      showAlert('Erro', error.response?.data?.message || 'Erro ao pagar fatura');
    }
  };

  if (loading) return (
    <div className="container">
      <div className="skeleton" style={{ width: '300px', height: '40px', marginBottom: '2rem' }}></div>
      <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(400px, 1fr))', gap: '2rem' }}>
        <div className="card skeleton" style={{ height: '300px' }}></div>
        <div className="card skeleton" style={{ height: '300px' }}></div>
        <div className="card skeleton" style={{ gridColumn: '1 / -1', height: '400px' }}></div>
      </div>
    </div>
  );

  if (!customer) return <p>Cliente não encontrado.</p>;

  const hasPendingInvoices = invoices.some(inv => inv.status === 'ABERTA' || inv.status === 'VENCIDA');
  const hasOpenInvoices = invoices.some(inv => inv.status === 'ABERTA');
  const hasClosedInvoices = invoices.some(inv => inv.status === 'VENCIDA');

  return (
    <div className={isProcessing ? 'processing' : ''}>
      <h1 style={{ marginBottom: '2rem' }}>{customer.name}</h1>

      <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(400px, 1fr))', gap: '2rem' }}>
        {/* Informações Básicas */}
        <div className="card">
          <h2 style={{ marginBottom: '1rem', display: 'flex', alignItems: 'center', gap: '0.5rem' }}>
            <Banknote size={24} color="var(--primary)" /> Conta
          </h2>
          <p><strong>CPF:</strong> {customer.cpf}</p>
          <p><strong>Email:</strong> {customer.email}</p>
          <p><strong>Telefone:</strong> {customer.phone}</p>
          <p style={{ fontSize: '1.25rem', marginTop: '1rem' }}>
            <strong>Saldo:</strong> {new Intl.NumberFormat('pt-BR', { style: 'currency', currency: 'BRL' }).format(customer.balance || 0)}
          </p>

          <div style={{ marginTop: '1.5rem', borderTop: '1px solid var(--border)', paddingTop: '1rem' }}>
            <label style={{ display: 'block', marginBottom: '0.5rem', fontWeight: '500' }}>Depositar</label>
            <div style={{ display: 'flex', gap: '0.5rem' }}>
              <input
                type="text"
                className="form-control"
                placeholder="0,00"
                value={depositAmount}
                onChange={e => setDepositAmount(maskCurrency(e.target.value))}
                disabled={isProcessing}
              />
              <button className="btn btn-primary" onClick={handleDeposit} disabled={isProcessing}>Depositar</button>
            </div>
          </div>

          <div style={{ marginTop: '1.5rem' }}>
            <label style={{ display: 'block', marginBottom: '0.5rem', fontWeight: '500' }}>Chave PIX</label>
            <div style={{ display: 'flex', gap: '0.5rem' }}>
              <input
                type="text"
                className="form-control"
                placeholder="Chave PIX"
                value={pixKey}
                onChange={e => setPixKey(e.target.value)}
                disabled={isProcessing}
              />
              <button className="btn btn-outline" onClick={handleUpdatePixKey} disabled={isProcessing}>Salvar</button>
            </div>
          </div>
        </div>

        {/* Cartão */}
        <div className="card">
          <h2 style={{ marginBottom: '1rem', display: 'flex', alignItems: 'center', gap: '0.5rem' }}>
            <CreditCard size={24} color="var(--primary)" /> Cartão de Crédito
          </h2>
          {cardDetails && cardDetails.cartao && (cardDetails.cartao.status === 'ACTIVE' || cardDetails.cartao.status === 'BLOCKED') ? (
            <>
              <p><strong>Número:</strong> {cardDetails.cartao.numeroCartao}</p>
              <p><strong>Saldo Depositado (Limite):</strong> {new Intl.NumberFormat('pt-BR', { style: 'currency', currency: 'BRL' }).format(cardDetails.cartao.valorDepositado)}</p>
              <p><strong>Fatura Atual:</strong> {new Intl.NumberFormat('pt-BR', { style: 'currency', currency: 'BRL' }).format(cardDetails.cartao.valorFatura)}</p>
              <p><strong>Limite Disponível:</strong> {new Intl.NumberFormat('pt-BR', { style: 'currency', currency: 'BRL' }).format(cardDetails.cartao.valorDepositado - cardDetails.cartao.valorFatura)}</p>
              <p><strong>Status:</strong> <span className={`badge ${cardDetails.cartao.status === 'ACTIVE' ? 'badge-success' : 'badge-blocked'}`}>{cardDetails.cartao.status === 'ACTIVE' ? 'ATIVO' : 'BLOQUEADO (FATURA FECHADA)'}</span></p>
              
              <div style={{ display: 'flex', flexWrap: 'wrap', gap: '1rem', marginTop: '1.5rem' }}>
                <button className="btn btn-outline" onClick={handleLoadCard} disabled={isProcessing}>Aumentar Limite</button>
                {!hasClosedInvoices && cardDetails.cartao.status === 'ACTIVE' && (
                  <button className="btn btn-primary" onClick={handlePurchase} disabled={isProcessing}>
                    Comprar
                  </button>
                )}
                <button 
                  className="btn btn-outline" 
                  style={{ 
                    borderColor: hasPendingInvoices ? 'var(--border)' : 'var(--danger)', 
                    color: hasPendingInvoices ? 'var(--text-muted)' : 'var(--danger)', 
                    cursor: hasPendingInvoices ? 'not-allowed' : 'pointer' 
                  }} 
                  onClick={handleDeactivateCard}
                  disabled={hasPendingInvoices || isProcessing}
                  title={hasPendingInvoices ? "Pague todas as faturas antes de desativar" : ""}
                >
                  Desativar Cartão
                </button>
              </div>
            </>
          ) : (
            <div style={{ textAlign: 'center', padding: '1rem' }}>
              <p style={{ color: 'var(--text-muted)', marginBottom: '1rem' }}>
                {cardDetails?.cartao?.status === 'INACTIVE' ? 'Este cartão está desativado.' : 'Nenhum cartão ativo.'}
              </p>
              <button className="btn btn-primary" onClick={handleActivateCard} disabled={isProcessing}>
                {cardDetails?.cartao?.status === 'INACTIVE' ? 'Reativar Cartão' : 'Ativar Cartão'}
              </button>
            </div>
          )}
        </div>

        {/* Faturas */}
        <div className="card" style={{ gridColumn: '1 / -1' }}>
          <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '1rem' }}>
            <h2 style={{ display: 'flex', alignItems: 'center', gap: '0.5rem' }}>
              <FileText size={24} color="var(--primary)" /> Faturas e Compras
            </h2>
            <div style={{ display: 'flex', gap: '0.5rem' }}>
              <button className="btn btn-outline" onClick={handleCloseInvoice} disabled={!hasOpenInvoices || isProcessing}>
                Fechar Fatura
              </button>
              {hasClosedInvoices && (
                <button className="btn btn-primary" onClick={() => setIsPayModalOpen(true)} disabled={isProcessing}>
                  Pagar Fatura
                </button>
              )}
            </div>
          </div>
          <table className="table">
            <thead>
              <tr>
                <th>Descrição</th>
                <th>Valor</th>
                <th>Status</th>
              </tr>
            </thead>
            <tbody>
              {invoices.map((inv: any) => (
                <tr key={inv.id}>
                  <td>{inv.descricao || 'Compra no cartão'}</td>
                  <td>{new Intl.NumberFormat('pt-BR', { style: 'currency', currency: 'BRL' }).format(inv.valor)}</td>
                  <td>
                    <span className={`badge ${inv.status === 'PAGA' ? 'badge-success' : (inv.status === 'VENCIDA' ? 'badge-danger' : 'badge-warning')}`}>
                      {inv.status}
                    </span>
                  </td>
                </tr>
              ))}
              {invoices.length === 0 && (
                <tr>
                  <td colSpan={3} style={{ textAlign: 'center', padding: '1rem', color: 'var(--text-muted)' }}>
                    Nenhuma fatura encontrada.
                  </td>
                </tr>
              )}
            </tbody>
          </table>
        </div>
      </div>

      {isLimitModalOpen && (
        <div className="modal-overlay">
          <div className="modal-content">
            <div className="modal-header">
              <h2>Aumentar Limite</h2>
              <p style={{ color: 'var(--text-muted)', fontSize: '0.875rem' }}>
                O valor será retirado do seu saldo bancário.
              </p>
            </div>
            <div className="form-group">
              <label>Valor para Adicionar ao Limite</label>
              <input
                type="text"
                className="form-control"
                placeholder="0,00"
                autoFocus
                value={newLimitAmount}
                onChange={e => setNewLimitAmount(maskCurrency(e.target.value))}
              />
            </div>
            <div className="modal-footer">
              <button className="btn btn-outline" onClick={() => setIsLimitModalOpen(false)}>
                Cancelar
              </button>
              <button className="btn btn-primary" onClick={handleConfirmLimit}>
                Confirmar Carga
              </button>
            </div>
          </div>
        </div>
      )}

      {isPurchaseModalOpen && (
        <div className="modal-overlay">
          <div className="modal-content">
            <div className="modal-header">
              <h2>Comprar</h2>
              <p style={{ color: 'var(--text-muted)', fontSize: '0.875rem' }}>
                A compra será registrada na sua fatura atual.
              </p>
            </div>
            <div className="form-group">
              <label>Descrição da Compra</label>
              <input
                type="text"
                className="form-control"
                placeholder="Ex: Supermercado, Amazon, etc."
                autoFocus
                value={purchaseDescription}
                onChange={e => setPurchaseDescription(e.target.value)}
              />
            </div>
            <div className="form-group">
              <label>Valor da Compra</label>
              <input
                type="text"
                className="form-control"
                placeholder="0,00"
                value={purchaseAmount}
                onChange={e => setPurchaseAmount(maskCurrency(e.target.value))}
              />
            </div>
            <div className="modal-footer">
              <button className="btn btn-outline" onClick={() => setIsPurchaseModalOpen(false)}>
                Cancelar
              </button>
              <button 
                className="btn btn-primary" 
                onClick={handleConfirmPurchase}
                disabled={!purchaseDescription.trim() || parseCurrencyToNumber(purchaseAmount) <= 0}
                style={{ opacity: (!purchaseDescription.trim() || parseCurrencyToNumber(purchaseAmount) <= 0) ? 0.5 : 1, cursor: (!purchaseDescription.trim() || parseCurrencyToNumber(purchaseAmount) <= 0) ? 'not-allowed' : 'pointer' }}
              >
                Confirmar Compra
              </button>
            </div>
          </div>
        </div>
      )}

      {isPayModalOpen && (
        <div className="modal-overlay">
          <div className="modal-content">
            <div className="modal-header">
              <h2>Pagar Fatura</h2>
              <p style={{ color: 'var(--text-muted)', fontSize: '0.875rem' }}>
                Escolha o método de pagamento para as faturas vencidas.
              </p>
            </div>
            <div style={{ display: 'flex', flexDirection: 'column', gap: '1rem' }}>
              <button className="btn btn-outline" style={{ textAlign: 'left', padding: '1rem' }} onClick={() => handlePayInvoice('BANK_BALANCE')}>
                <strong>Saldo da Conta</strong>
                <p style={{ fontSize: '0.75rem', margin: 0 }}>Usar o saldo disponível na conta bancária</p>
              </button>
              <button className="btn btn-outline" style={{ textAlign: 'left', padding: '1rem' }} onClick={() => handlePayInvoice('CARD_DEPOSIT')}>
                <strong>Saldo do Cartão</strong>
                <p style={{ fontSize: '0.75rem', margin: 0 }}>Usar o limite depositado no cartão</p>
              </button>
            </div>
            <div className="modal-footer">
              <button className="btn btn-outline" onClick={() => setIsPayModalOpen(false)}>
                Cancelar
              </button>
            </div>
          </div>
        </div>
      )}

      {isCloseInvoiceModalOpen && (
        <div className="modal-overlay">
          <div className="modal-content">
            <div className="modal-header">
              <h2>Fechar Fatura</h2>
            </div>
            <div style={{ marginBottom: '1.5rem' }}>
              <p>Deseja fechar a fatura atual? Novas compras não serão permitidas até o pagamento.</p>
            </div>
            <div className="modal-footer">
              <button className="btn btn-outline" onClick={() => setIsCloseInvoiceModalOpen(false)}>
                Cancelar
              </button>
              <button className="btn btn-primary" onClick={handleConfirmCloseInvoice}>
                Confirmar Fechamento
              </button>
            </div>
          </div>
        </div>
      )}

      {alertModal.isOpen && (
        <div className="modal-overlay">
          <div className="modal-content" style={{ borderTop: `4px solid ${alertModal.type === 'success' ? 'var(--success)' : 'var(--danger)'}` }}>
            <div className="modal-header">
              <h2 style={{ color: alertModal.type === 'success' ? 'var(--success)' : 'var(--danger)' }}>
                {alertModal.title}
              </h2>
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

export default CustomerDetails;
