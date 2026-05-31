# FinBank - Sistema de Microserviços Bancários

FinBank é uma plataforma bancária completa baseada em arquitetura de microserviços, que integra gestão de contas, transferências PIX e um sistema de cartão de crédito com faturas.

## 🚀 Arquitetura do Projeto

O sistema é composto por 5 microserviços principais que se comunicam via REST e Mensageria (RabbitMQ):

1.  **Api Gateway**: Porta de entrada única (Porta 8080) que roteia as requisições para os serviços internos.
2.  **Eureka Server**: Service Discovery para registro e localização dos microserviços.
3.  **MS-Cliente**: Gestão de dados cadastrais, saldos bancários e chaves PIX.
4.  **MS-Pix**: Processamento de transferências PIX assíncronas.
5.  **MS-Cartao**: Gestão de limite, ativação de cartões e faturas.
6.  **MS-Fatura**: Registro de compras no crédito, fechamento e pagamento de faturas.
7.  **Frontend**: Interface web em React para interação com o usuário.

## 🛠 Tecnologias Utilizadas

*   **Backend**: Java 21, Spring Boot 3.4.x, Spring Cloud, Spring Data JPA, OpenFeign.
*   **Frontend**: React (TypeScript), Vite, Lucide React (Ícones), Axios.
*   **Mensageria**: RabbitMQ (com padrão Pub/Sub via Fanout Exchanges).
*   **Banco de Dados**: PostgreSQL.
*   **Containerização**: Docker e Docker Compose.

## 📦 Como Executar

Certifique-se de ter o **Docker** e o **Docker Compose** instalados em sua máquina.

1.  Clone o repositório.
2.  Na raiz do projeto, execute:
    ```bash
    docker-compose up --build
    ```
3.  Aguarde todos os containers subirem (o Eureka Server e o Postgres podem levar alguns segundos a mais para ficarem prontos).

## 🖥 Acesso às Interfaces

*   **Frontend**: [http://localhost:3000](http://localhost:3000)
*   **API Gateway**: [http://localhost:8080](http://localhost:8080)
*   **Eureka Dashboard**: [http://localhost:8761](http://localhost:8761)
*   **RabbitMQ Manager**: [http://localhost:15672](http://localhost:15672) (guest/guest)

## 🛠️ Como Testar o Sistema (Roteiro)

Para validar o funcionamento ponta-a-ponta, siga este script:

### 1. Fluxo de Onboarding e Saldo
*   **Cadastro**: No menu **Clientes**, crie um usuário (Ex: `Alan Turing`, CPF: `12345678901`, Tel: `11988887777`).
*   **Depósito**: Abra os detalhes do cliente e deposite `R$ 5.000,00`. 
    *   *Verificação*: O saldo deve atualizar após ~2s (devido ao processamento assíncrono).

### 2. Gestão de Cartão e Limite
*   **Ativação**: Clique em **Ativar Cartão**. O sistema gerará um número fictício.
*   **Limite**: Clique em **Aumentar Limite** e coloque `R$ 2.000,00`.
    *   *Regra*: Esse valor sairá do seu saldo bancário (`R$ 5.000,00` -> `R$ 3.000,00`) e ficará "travado" no cartão.

### 3. Compras e Fatura
*   **Compra**: Use o botão **Comprar** (Ex: `Amazon`, `R$ 1.500,00`).
*   **Limite Negado**: Tente outra compra de `R$ 600,00`. O sistema deve negar via pop-up, pois o limite disponível agora é apenas `R$ 500,00`.
*   **Fatura**: Clique em **Fechar Fatura**. O cartão ficará com status **BLOQUEADO**.
*   **Pagamento**: Clique em **Pagar Fatura** e escolha um método:
    *   **Saldo da Conta**: Debita do saldo bancário principal (Ex: os `R$ 3.000,00` restantes).
    *   **Saldo do Cartão**: Abate o valor da dívida do limite que você carregou (útil para "limpar" o cartão sem mexer na conta).
    *   *Verificação*: A fatura muda para **PAGA** e o cartão volta a ficar **ATIVO**.

### 4. Transferência PIX
*   **Configuração**: Cadastre uma chave PIX (Ex: `alan@email.com`).
*   **Envio**: Crie um segundo cliente, volte para a aba **PIX** e transfira `R$ 100,00` do primeiro para o segundo usando a chave cadastrada.

> **Dica**: Acompanhe os logs dos containers ou o dashboard do RabbitMQ (`localhost:15672`) para ver as mensagens trafegando entre os serviços durante as operações.


## 🛡 Segurança e Validações

*   **CORS**: Configurado globalmente no Gateway para permitir a comunicação com o Frontend.
*   **Integridade**: Validações de saldo síncronas antes do envio de mensagens assíncronas para evitar faturas pagas sem saldo.
*   **Consistência**: Uso de Pub/Sub para garantir que o débito bancário e o desbloqueio do cartão ocorram simultaneamente.