# FinBank - Plataforma de Microserviços Bancários

FinBank é uma aplicação distribuída de alta fidelidade que simula um ecossistema bancário digital moderno. O projeto utiliza uma arquitetura baseada em microserviços para gerenciar contas, transações PIX e operações de crédito de forma escalável e resiliente.

---

## 1. Descrição do Domínio e Objetivos

### Domínio
O projeto insere-se no domínio de **Sistemas Financeiros (Fintechs)**, focando em operações bancárias de varejo para pessoas físicas. O sistema lida com conceitos críticos como saldo bancário, chaves de endereçamento PIX, limite de crédito e faturas.

### Objetivos do Serviço
*   **Gestão de Identidade e Ativos**: Prover um cadastro robusto de clientes e controle rigoroso de saldo bancário.
*   **Interoperabilidade de Pagamentos**: Viabilizar transferências instantâneas (PIX) entre contas.
*   **Consumo de Crédito**: Oferecer um ciclo completo de cartão de crédito, desde a ativação e gestão de limite até a consolidação e liquidação de dívidas (faturas).
*   **Resiliência e Consistência**: Garantir que as operações financeiras mantenham a integridade dos dados mesmo em ambientes distribuídos, utilizando padrões de consistência eventual e síncrona.

---

## 2. Especificação de Requisitos e Stakeholders

### Stakeholders
1.  **Clientes (Usuários Finais)**: Indivíduos que utilizam a interface para gerenciar suas finanças.
2.  **Desenvolvedores/Maintainers**: Responsáveis pela evolução e sustentação técnica da plataforma.
3.  **Auditores de Sistemas**: Interessados na integridade e rastreabilidade das transações financeiras.

### Requisitos Funcionais (RF)
*   **RF01 - Cadastro de Cliente**: O sistema deve permitir o registro de usuários com validação de CPF único e telefone.
*   **RF02 - Gestão de Saldo**: O sistema deve permitir depósitos e manter o saldo atualizado em tempo real.
*   **RF03 - Transferência PIX**: O sistema deve realizar envios de valores entre contas via chaves cadastradas.
*   **RF04 - Ciclo de Crédito**: O sistema deve permitir ativação de cartão, definição de limite e simulação de compras.
*   **RF05 - Liquidação de Faturas**: O sistema deve permitir o fechamento e o pagamento de faturas utilizando saldo bancário ou saldo depositado no cartão.

### Requisitos Não-Funcionais (RNF)
*   **RNF01 - Escalabilidade**: Arquitetura baseada em microsserviços e Service Discovery.
*   **RNF02 - Disponibilidade**: Uso de mensageria (RabbitMQ) para desacoplamento e processamento assíncrono.
*   **RNF03 - Integridade**: Validações síncronas antes de operações críticas para evitar inconsistências financeiras.
*   **RNF04 - Usabilidade**: Interface frontend com feedback visual imediato (Toasts, Skeletons e Masks).

---

## 3. Modelagem do Sistema e Arquitetura

O FinBank utiliza uma arquitetura descentralizada onde cada serviço possui sua própria base de dados e responsabilidade bem definida.

### Diagrama de Casos de Uso
```mermaid
graph LR
    Cliente((Cliente))
    
    subgraph "FinBank System"
        UC1(Cadastrar Cliente)
        UC2(Realizar Depósito)
        UC3(Ativar/Desativar Cartão)
        UC4(Gerenciar Limite)
        UC5(Realizar Compra)
        UC6(Fechar Fatura)
        UC7(Pagar Fatura)
        UC8(Transferência PIX)
    end
    
    Cliente --- UC1
    Cliente --- UC2
    Cliente --- UC3
    Cliente --- UC4
    Cliente --- UC5
    Cliente --- UC6
    Cliente --- UC7
    Cliente --- UC8
```

### Diagrama de Componentes (Arquitetura)
```mermaid
graph TD
    subgraph Client_Side [Frontend]
        React[React App - Port 3000]
    end

    subgraph Infrastructure [Infraestrutura]
        Gateway[API Gateway - Port 8080]
        Eureka[Eureka Server - Port 8761]
        Rabbit[RabbitMQ - Fanout Exchange]
    end

    subgraph Microservices [Ecossistema de Microsserviços]
        MSC[MS-Cliente]
        MSCR[MS-Cartao]
        MSF[MS-Fatura]
        MSP[MS-Pix]
    end

    subgraph Database [Persistência]
        Postgres[(PostgreSQL)]
    end

    %% Conexões
    React -- REST/JSON --> Gateway
    Gateway -- Route --> MSC
    Gateway -- Route --> MSCR
    Gateway -- Route --> MSF
    Gateway -- Route --> MSP

    MSC & MSCR & MSF & MSP -- Register/Discover --> Eureka
    
    %% Mensageria
    MSF -- Publish Pagamento --> Rabbit
    Rabbit -- Fanout --> MSC
    Rabbit -- Fanout --> MSCR
    
    MSP -- Publish PIX --> Rabbit
    Rabbit -- Delivery --> MSC

    %% DB
    MSC & MSCR & MSF & MSP -- Persistence --> Postgres
```

### Diagrama de Implantação (Deployment)
```mermaid
graph LR
    subgraph Node_User [User Machine]
        Browser[Web Browser]
    end

    subgraph Docker_Environment [Docker Compose Network]
        Nginx[Nginx Container - Frontend]
        AppGate[Gateway Container]
        ServiceDiscovery[Eureka Container]
        Broker[RabbitMQ Container]
        DB[(Postgres Container)]
        
        subgraph Java_Runtime [Java 21 JRE]
            MS1[MS-Cliente]
            MS2[MS-Cartao]
            MS3[MS-Fatura]
            MS4[MS-Pix]
        end
    end

    Browser -- "HTTP (Port 3000)" --> Nginx
    Nginx -- "REST (Port 8080)" --> AppGate
    AppGate --> Java_Runtime
    Java_Runtime --> DB
    Java_Runtime -- "AMQP" --> Broker
```

---

## 4. Discussão: Aderência aos Princípios REST

O FinBank foi desenvolvido seguindo os princípios fundamentais da arquitetura REST para garantir uma comunicação eficiente e padronizada:

1.  **Identificação de Recursos**: Todos os endpoints são orientados a recursos (ex: `/api/customers`, `/api/faturas`). Utilizamos substantivos e não verbos nas URIs.
2.  **Manipulação via Representações**: O sistema utiliza JSON como padrão de intercâmbio de dados, permitindo que o cliente manipule o estado do recurso através dessas representações.
3.  **Mensagens Auto-descritivas**: Utilizamos os métodos HTTP de forma semântica:
    *   `GET`: Recuperação de dados (Idempotente).
    *   `POST`: Criação de novos recursos ou processos.
    *   `PATCH`: Atualizações parciais (ex: alteração de chave PIX).
    *   `DELETE`: Remoção de recursos.
4.  **Uso de Códigos de Status**: A aderência ao REST é reforçada pelo uso correto dos códigos HTTP:
    *   `201 Created` para novos cadastros.
    *   `400 Bad Request` para violações de regras de negócio (como saldo insuficiente).
    *   `404 Not Found` para recursos inexistentes.
5.  **Statelessness (Apatridia)**: O servidor não armazena o estado da sessão do cliente. Cada requisição contém todas as informações necessárias para ser processada de forma independente.

---

## 🛠 Tecnologias Utilizadas

*   **Backend**: Java 21, Spring Boot 3.4.x, Spring Cloud (Gateway, Eureka), OpenFeign.
*   **Frontend**: React (TypeScript), Vite, Lucide React, Axios.
*   **Mensageria**: RabbitMQ (Padrão Pub/Sub).
*   **Banco de Dados**: PostgreSQL 16.
*   **Infraestrutura**: Docker & Docker Compose.

---

## 📦 Como Executar

```bash
# Clone e entre na pasta
docker-compose up --build
```
Acesse o sistema em: **[http://localhost:3000](http://localhost:3000)**

---

## 🛠️ Como Testar o Sistema (Roteiro)

1.  **Criar um Cliente**: No menu **Clientes**, cadastre um usuário (Ex: `Alan Turing`, CPF: `12345678901`).
2.  **Adicionar Saldo**: Entre nos detalhes do cliente e deposite `R$ 5.000,00`.
3.  **Configurar Cartão**: Clique em **Ativar Cartão**, depois em **Aumentar Limite** e coloque `R$ 2.000,00`.
4.  **Realizar Compras**: Use o botão **Comprar** (Ex: `Amazon`, `R$ 1.500,00`). Tente uma compra acima do limite para ver o bloqueio.
5.  **Fatura**: Clique em **Fechar Fatura** (bloqueia o cartão) e depois em **Pagar Fatura** para reativá-lo.
6.  **PIX**: Crie um segundo cliente e realize uma transferência entre eles na aba lateral.