# SocketChat — Backend

Arquitetura de dois serviços Java (Spring Boot) com um frontend Angular separado.

## Módulos

| Módulo | Porta | Responsabilidade |
|---|---|---|
| `api-server` | 8080 | Autenticação, usuários, conversas, mensagens (único dono do banco) |
| `websocket-server` | 8081 | Entrega de mensagens em tempo real; sem acesso direto ao banco |

## Fluxo de uma mensagem

```
Angular ──WS──► websocket-server ──HTTP POST /messages──► api-server ──► PostgreSQL
                       │
                 broadcast para todos
                 os membros da conversa
```

O `websocket-server` nunca fala com o banco. Toda persistência e validação de
negócio passa pelo `api-server` via HTTP.

## Rodando localmente

### Pré-requisitos
- Java 17+
- Maven 3.9+
- Docker (para o PostgreSQL)

### 1. Suba o banco

```bash
docker compose up postgres -d
```

### 2. Configure as variáveis de ambiente

```bash
cp .env.example .env
# edite .env com seus valores
```

### 3. Suba o api-server

```bash
cd api-server
mvn spring-boot:run
```

### 4. Suba o websocket-server

```bash
cd websocket-server
mvn spring-boot:run
```

### Subir tudo com Docker

```bash
cp .env.example .env   # preencha JWT_SECRET
docker compose up --build
```

## Endpoints do api-server (8080)

### Auth (público)
| Método | Caminho | Descrição |
|---|---|---|
| POST | `/auth/register` | Cria conta |
| POST | `/auth/login` | Retorna JWT |

### Usuários (JWT)
| Método | Caminho | Descrição |
|---|---|---|
| GET | `/users` | Lista todos |
| GET | `/users/{id}` | Busca por ID |
| GET | `/users/by-username/{username}` | Busca por username |

### Conversas (JWT)
| Método | Caminho | Descrição |
|---|---|---|
| GET | `/conversations` | Minhas conversas |
| POST | `/conversations/private` | Abre/busca conversa privada |
| POST | `/conversations/group` | Cria grupo |

### Mensagens (JWT)
| Método | Caminho | Descrição |
|---|---|---|
| GET | `/messages/conversation/{id}` | Histórico paginado |
| POST | `/messages` | Persiste mensagem *(uso interno do websocket-server)* |

## WebSocket (8081)

Conectar: `ws://localhost:8081/ws/chat?token=<JWT>`

### Payload enviado pelo cliente
```json
{ "conversationId": "uuid", "content": "texto" }
```

### Eventos recebidos pelo cliente
```json
{ "event": "MESSAGE",    "conversationId": "...", "messageId": "...", "senderId": "...", "senderUsername": "...", "content": "...", "timestamp": "..." }
{ "event": "USER_JOINED","conversationId": "...", "senderId": "...", "senderUsername": "..." }
{ "event": "USER_LEFT",  "conversationId": "...", "senderId": "...", "senderUsername": "..." }
{ "event": "ERROR",      "message": "..." }
```
