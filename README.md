# 🏦 Sistema Bancário com Microserviços e Kafka

![Java](https://img.shields.io/badge/Java-21-orange?style=for-the-badge&logo=java)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.4.4-brightgreen?style=for-the-badge&logo=spring)
![Apache Kafka](https://img.shields.io/badge/Apache%20Kafka-Latest-231F20?style=for-the-badge&logo=apache-kafka)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-16-blue?style=for-the-badge&logo=postgresql)
![MongoDB](https://img.shields.io/badge/MongoDB-Latest-green?style=for-the-badge&logo=mongodb)
![Docker](https://img.shields.io/badge/Docker-Latest-blue?style=for-the-badge&logo=docker)

## 📋 Índice

- [📖 Introdução](#-introdução)
- [🚀 Tecnologias](#-tecnologias)
- [🏗️ Arquitetura](#️-arquitetura)
- [🔄 Padrão Saga Orquestrador](#-padrão-saga-orquestrador)
- [🔧 Microsserviços](#-microsserviços)
- [📊 Tópicos Kafka](#-tópicos-kafka)
- [⚙️ Configurações](#️-configurações)
- [🐳 Como Executar](#-como-executar)
- [🛠️ Endpoints da API](#️-endpoints-da-api)
- [📝 Estrutura de Dados](#-estrutura-de-dados)

## 📖 Introdução

Este projeto implementa um **sistema bancário distribuído** utilizando arquitetura de **microserviços** com **Apache Kafka** para comunicação assíncrona entre os serviços. O sistema utiliza o padrão **Saga Orquestrador** para garantir a consistência transacional em operações distribuídas.

O sistema permite:

- ✅ Cadastro de clientes
- ✅ Criação de contas bancárias
- ✅ Depósitos e transferências
- ✅ Notificações por email
- ✅ Controle transacional distribuído
- ✅ Monitoramento com RedPanda Console

## 🚀 Tecnologias

### Backend

- **☕ Java 21** - Linguagem de programação
- **🍃 Spring Boot 3.4.4** - Framework principal
- **🔄 Spring Kafka** - Integração com Apache Kafka
- **💾 Spring Data JPA** - Persistência para PostgreSQL
- **🍃 Spring Data MongoDB** - Persistência para MongoDB
- **📧 Spring Mail** - Envio de emails
- **🔍 Spring Cloud Eureka** - Service Discovery

### Bancos de Dados

- **🐘 PostgreSQL 16** - Banco relacional para clientes e contas
- **🍃 MongoDB** - Banco NoSQL para controle de sagas

### Infraestrutura

- **🔄 Apache Kafka** - Message Broker
- **🐳 Docker & Docker Compose** - Containerização
- **📊 RedPanda Console** - Interface para monitoramento do Kafka

### Ferramentas

- **🛠️ Gradle** - Gerenciamento de dependências
- **🏷️ Lombok** - Redução de boilerplate

## 🏗️ Arquitetura

```mermaid
graph TD
    A[Cliente] --> B[Eureka Server :8761]
    A --> C[Microsserviço Clientes :8090]
    A --> D[Microsserviço Contas :8091]

    C --> E[(PostgreSQL Clientes :5433)]
    D --> F[(PostgreSQL Contas :5434)]

    C --> G[Apache Kafka :9092]
    D --> G
    H[Microsserviço Orquestrador :8100] --> G
    I[Microsserviço Notificações :8092] --> G

    H --> J[(MongoDB Orquestrador :27018)]
    I --> K[📧 SMTP Server]

    L[RedPanda Console :8081] --> G
```

## 🔄 Padrão Saga Orquestrador

O sistema implementa o **padrão Saga Orquestrador** para gerenciar transações distribuídas. O microsserviço **Orquestrador** coordena toda a sequência de operações:

### Fluxo de Criação de Conta

1. 🎯 **Orquestrador** inicia a saga
2. 👤 **Clientes** - Verifica/cria cliente
3. 💳 **Contas** - Cria conta bancária
4. 📧 **Notificações** - Envia email de confirmação
5. ✅ **Finalização** - Marca saga como concluída

### Fluxo de Transferência

1. 🎯 **Orquestrador** inicia a saga
2. 💳 **Contas** - Valida e executa transferência
3. 📧 **Notificações** - Notifica as partes envolvidas
4. ✅ **Finalização** - Marca saga como concluída

### Controle de Falhas

- ❌ Cada microsserviço pode falhar e reportar erro
- 🔄 O orquestrador gerencia compensação (rollback)
- 📝 Todas as operações são logadas no MongoDB

## 🔧 Microsserviços

### 🏢 Eureka Server

**Porta:** 8761  
**Descrição:** Service Discovery e registro de microsserviços  
**Banco:** Não possui

### 👥 Microsserviço Clientes

**Porta:** 8090  
**Descrição:** Gerencia cadastro e consulta de clientes  
**Banco:** PostgreSQL (porta 5433)  
**Funcionalidades:**

- Cadastro de clientes
- Consulta por CPF
- Listagem de todos os clientes

### 💳 Microsserviço Contas

**Porta:** 8091  
**Descrição:** Gerencia contas bancárias e transações  
**Banco:** PostgreSQL (porta 5434)  
**Funcionalidades:**

- Criação de contas
- Depósitos e transferências
- Consulta de contas por CPF
- Ativação/desativação de contas

### 🎯 Microsserviço Orquestrador

**Porta:** 8100  
**Descrição:** Coordena sagas e transações distribuídas  
**Banco:** MongoDB (porta 27018)  
**Funcionalidades:**

- Gerenciamento de sagas
- Coordenação de fluxos transacionais
- Controle de compensação

### 📧 Microsserviço Notificações

**Porta:** 8092  
**Descrição:** Envia notificações por email  
**Banco:** Não possui  
**Funcionalidades:**

- Envio de emails de confirmação
- Notificações de transações

## 📊 Tópicos Kafka

| Tópico              | Descrição               | Producer        | Consumer     |
| ------------------- | ----------------------- | --------------- | ------------ |
| `orquestrador`      | Eventos do orquestrador | Clientes/Contas | Orquestrador |
| `orquestrador-fail` | Falhas do orquestrador  | Vários          | Orquestrador |
| `contas`            | Eventos de contas       | Orquestrador    | Contas       |
| `contas-fail`       | Falhas de contas        | Contas          | Orquestrador |
| `notificacoes`      | Eventos de notificação  | Orquestrador    | Notificações |
| `notificacoes-fail` | Falhas de notificação   | Notificações    | Orquestrador |
| `clientes-fail`     | Falhas de clientes      | Clientes        | Orquestrador |
| `finalizar`         | Finalização de saga     | Notificações    | Orquestrador |
| `finalizar-fail`    | Falha na finalização    | Vários          | Orquestrador |

## ⚙️ Configurações

### Variáveis de Ambiente Necessárias

```bash
# Configurações do Kafka
KAFKA_BROKER=localhost:9092

# Configurações de Email
MAIL_HOST=smtp.gmail.com
MAIL_PORT=587
MAIL_USERNAME=seu-email@gmail.com
MAIL_PASSWORD=sua-senha-de-app
```

### Portas dos Serviços

| Serviço             | Porta | URL                   |
| ------------------- | ----- | --------------------- |
| Eureka Server       | 8761  | http://localhost:8761 |
| Clientes            | 8090  | http://localhost:8090 |
| Contas              | 8091  | http://localhost:8091 |
| Notificações        | 8092  | http://localhost:8092 |
| Orquestrador        | 8100  | http://localhost:8100 |
| PostgreSQL Clientes | 5433  | localhost:5433        |
| PostgreSQL Contas   | 5434  | localhost:5434        |
| MongoDB             | 27018 | localhost:27018       |
| Kafka               | 9092  | localhost:9092        |
| RedPanda Console    | 8081  | http://localhost:8081 |

## 🐳 Como Executar

### 1. Pré-requisitos

- Docker e Docker Compose instalados
- Java 21 instalado
- Configurar variáveis de ambiente para email

### 2. Subir Infraestrutura

```bash
# Subir bancos de dados e Kafka
docker-compose -f docker-compose-local.yml up -d
```

### 3. Executar Microsserviços

**Executar na seguinte ordem:**

```bash
# 1. Eureka Server
cd server
./gradlew bootRun

# 2. Orquestrador
cd orquestrador
./gradlew bootRun

# 3. Clientes
cd clientes
./gradlew bootRun

# 4. Contas
cd contas
./gradlew bootRun

# 5. Notificações
cd notificacoes
./gradlew bootRun
```

### 4. Verificar Status

- **Eureka Dashboard:** http://localhost:8761
- **RedPanda Console:** http://localhost:8081

## 🛠️ Endpoints da API

### 👥 Microsserviço Clientes (8090)

#### 📝 Cadastrar Cliente

```http
POST /clientes
Content-Type: application/json

{
  "nome": "João Silva",
  "cpf": "12345678901",
  "email": "joao@email.com"
}
```

#### 📋 Listar Todos os Clientes

```http
GET /clientes
```

#### 🔍 Buscar Cliente por CPF

```http
GET /clientes/cpf/{cpf}
```

### 💳 Microsserviço Contas (8091)

#### 💼 Cadastrar Conta

```http
POST /contas/cadastrar
Content-Type: application/json

{
  "cpf": "12345678901"
}
```

#### 💰 Realizar Depósito

```http
PATCH /contas/deposito
Content-Type: application/json

{
  "contaId": 1,
  "cpf": "12345678901",
  "valor": 1000.00
}
```

#### 💸 Realizar Transferência

```http
PATCH /contas/transferir
Content-Type: application/json

{
  "contaPagadoraId": 1,
  "contaRecebedoraId": 2,
  "cpf": "12345678901",
  "valor": 500.00
}
```

#### 🔍 Buscar Contas por CPF

```http
GET /contas/cpf/{cpf}
```

#### 🔍 Buscar Conta por ID

```http
GET /contas/id/{id}
```

#### 🔄 Ativar/Desativar Conta

```http
PATCH /contas/desativar-ativar/{id}
```

## 📝 Estrutura de Dados

### 👤 Cliente

```json
{
	"id": 1,
	"nome": "João Silva",
	"cpf": "12345678901",
	"email": "joao@email.com",
	"telefone": "11999999999",
	"endereco": "Rua das Flores, 123",
	"dataNascimento": "1990-05-15"
}
```

### 💳 Conta

```json
{
	"id": 1,
	"cpf": "12345678901",
	"saldo": 1000.0,
	"ativa": true
}
```

### 🎯 Saga (Orquestrador)

```json
{
	"id": "saga123",
	"operacao": "CRIAR_CONTA",
	"cpf": "12345678901",
	"email": "joao@email.com",
	"inicio": "2024-01-15T10:00:00Z",
	"fim": "2024-01-15T10:01:00Z",
	"passos": [
		{
			"nome": "CLIENTE",
			"status": "sucesso",
			"timestamp": "2024-01-15T10:00:15Z"
		},
		{
			"nome": "CONTA",
			"status": "sucesso",
			"timestamp": "2024-01-15T10:00:30Z"
		},
		{
			"nome": "NOTIFICACAO",
			"status": "sucesso",
			"timestamp": "2024-01-15T10:00:45Z"
		}
	],
	"statusFinal": "sucesso"
}
```

## 📊 Monitoramento

### RedPanda Console

Acesse http://localhost:8081 para:

- 👀 Visualizar tópicos Kafka
- 📈 Monitorar mensagens em tempo real
- 🔍 Debuggar fluxos de dados
- 📊 Acompanhar performance

### Eureka Dashboard

Acesse http://localhost:8761 para:

- 🏢 Verificar serviços registrados
- ❤️ Monitorar health checks
- 🔍 Status dos microsserviços
