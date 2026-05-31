/**
 * Formata um valor numérico ou string para o formato de moeda brasileiro (BRL).
 * Ex: 1000 -> "1.000,00"
 */
export const formatCurrency = (value: number | string): string => {
  const amount = typeof value === 'string' ? parseFloat(value) : value;
  if (isNaN(amount)) return '0,00';
  
  return new Intl.NumberFormat('pt-BR', {
    minimumFractionDigits: 2,
    maximumFractionDigits: 2,
  }).format(amount);
};

/**
 * Transforma o valor visual da máscara (ex: "1.000,00") de volta para um número puro (ex: 1000.00)
 */
export const parseCurrencyToNumber = (value: string): number => {
  if (!value) return 0;
  // Remove pontos de milhar e substitui a vírgula decimal por ponto
  const cleanValue = value.replace(/\./g, '').replace(',', '.');
  return parseFloat(cleanValue) || 0;
};

/**
 * Máscara de entrada para valores monetários enquanto digita.
 * Lógica: Trata o input como centavos totais e divide por 100.
 */
export const maskCurrency = (value: string): string => {
  // Remove tudo que não for número
  let cleanValue = value.replace(/\D/g, '');
  
  if (!cleanValue) return '0,00';
  
  // Converte para centavos e formata
  const cents = parseInt(cleanValue, 10);
  const amount = cents / 100;
  
  return formatCurrency(amount);
};

/**
 * Máscara para telefone brasileiro com 11 dígitos: (XX) XXXXX-XXXX
 */
export const maskPhone = (value: string): string => {
  let cleanValue = value.replace(/\D/g, '').slice(0, 11);
  
  if (cleanValue.length <= 2) {
    return cleanValue.length > 0 ? `(${cleanValue}` : '';
  }
  if (cleanValue.length <= 6) {
    return `(${cleanValue.slice(0, 2)}) ${cleanValue.slice(2)}`;
  }
  if (cleanValue.length <= 10) {
    return `(${cleanValue.slice(0, 2)}) ${cleanValue.slice(2, 6)}-${cleanValue.slice(6)}`;
  }
  return `(${cleanValue.slice(0, 2)}) ${cleanValue.slice(2, 7)}-${cleanValue.slice(7)}`;
};
