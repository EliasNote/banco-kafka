# Banco-Kafka

Um projeto de microserviços Java/Spring Boot que implementa o padrão Saga de orquestração usando Apache Kafka.  
Ele é composto por quatro módulos principais:

- **orquestrador**: coordena a saga, persistindo o estado no MongoDB e publicando eventos.
- **clientes**: gerencia dados de clientes e inicia a saga de criação de conta.
- **contas**: gerencia contas e transações (criar, depositar, transferir, ativar/desativar) no PostgreSQL.
- **notificacoes**: envia notificações por e‑mail ao final da saga.

---

## Arquitetura

1. **Saga Orquestrada**

   - O módulo _clientes_ publica um evento de criação de cliente.
   - O _orquestrador_ recebe, persiste e encaminha o evento à fila `contas`.
   - O _contas_ processa, atualiza o repositório e publica sucesso/falha de volta ao orquestrador.
   - Por fim, o _notificacoes_ envia e‑mail de confirmação.

2. **Tópicos Kafka**
   - `orquestrador`
   - `orquestrador-fail`
   - `contas`
   - `contas-fail`
   - `notificacoes`
   - `notificacoes-fail`
   - `finalizar`
   - `finalizar-fail`

---

## Tecnologias

- Java 21
- Spring Boot 3.4.x
- Spring Kafka
- Spring Data JPA + PostgreSQL (contas)
- Spring Data MongoDB (orquestrador)
- Spring Boot Mail (notificacoes)
- Lombok
- Jackson

---

## Pré-requisitos

- Java 21+ instalado
- Docker (opcional, para Kafka/Zookeeper, PostgreSQL e MongoDB)
- Kafka + Zookeeper
- PostgreSQL
- MongoDB
- Conta SMTP configurada (no módulo notificações)

---

## Configuração

1. Defina variáveis de ambiente ou crie `application-*.properties` em cada módulo:

   - `spring.kafka.bootstrap-servers`
   - `spring.kafka.consumer.group-id`
   - `spring.kafka.topic.*`
   - _contas_: `spring.datasource.url`, `spring.jpa.properties.*`
   - _orquestrador_: `spring.data.mongodb.uri`
   - _notificacoes_: `spring.mail.host`, `spring.mail.username`, `spring.mail.password`

2. Em cada subprojeto, revise o arquivo `build.gradle` e ajustes de versões conforme necessário.

---

## Como executar (local)

```bash
# Iniciar bancos e Kafka (exemplo Docker Compose)
docker-compose up -d

# No root do projeto, build geral:
./gradlew build

# Em terminais separados:
cd clientes && ../gradlew bootRun
cd orquestrador && ../gradlew bootRun
cd contas && ../gradlew bootRun
cd notificacoes && ../gradlew bootRun
```

---

## Endpoints

### Clientes

- POST `/clientes`  
  Corpo:
  ```json
  {
  	"nome": "João",
  	"cpf": "00000000000",
  	"email": "joao@ex.com"
  }
  ```

### Contas

- POST `/contas/cadastrar`  
  `{ "cpf": "00000000000" }`
- PATCH `/contas/deposito`  
  `{ "contaId": 1, "cpf": "000…", "valor": 100.0 }`
- PATCH `/contas/transferir`  
  `{ "contaPagadoraId":1,"contaRecebedoraId":2,"cpf":"000…","valor":50.0 }`
- PATCH `/contas/desativar-ativar/{id}`
- GET `/contas/cpf/{cpf}`
- GET `/contas/id/{id}`

### Notificações

- Não expõe API REST; consome eventos finais para disparar e‑mail.

---

## Testes

- Cada módulo inclui testes com JUnit 5 e spring-kafka-test.
- Para executar todos:
  ```bash
  ./gradlew test
  ```

---

## Fluxo de CI/CD

1. Build e validação de código.
2. Testes unitários e de integração.
3. Deploy dos contêineres em ambiente de staging/produção.

---

## Observações

- Use os enuns `ETopic` de cada módulo para referenciar tópicos Kafka.
- Ajuste políticas de retry e dead-letter conforme necessidade.
- Documente novas operações e eventos no README conforme evolui o projeto.
