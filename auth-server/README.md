# auth-server

Módulo de autenticação do **chat-app**. Responsável por:

- Registrar e autenticar usuários
- Emitir tokens JWT assinados com HMAC-SHA256
- Validar tokens para outros serviços (websocket-server)

---

## Endpoints

| Método | Path             | Autenticação | Descrição                              |
|--------|------------------|--------------|----------------------------------------|
| POST   | `/auth/login`    | Pública      | Autentica e retorna JWT                |
| POST   | `/auth/register` | Pública      | Cria conta e retorna JWT               |
| POST   | `/auth/validate` | Bearer JWT   | Valida token (uso interno pelo WS)     |

### POST /auth/login
```json
// Request
{ "username": "alice", "password": "senha123" }

// Response 200
{
  "accessToken": "eyJ...",
  "tokenType": "Bearer",
  "expiresIn": 3600,
  "username": "alice",
  "role": "ROLE_USER"
}
```

### POST /auth/validate
```
Header: Authorization: Bearer <token>
```
```json
// Response 200 — token válido
{ "valid": true, "username": "alice", "role": "ROLE_USER" }

// Response 401 — token inválido/expirado
{ "valid": false }
```

---

## Configuração

Variáveis de ambiente necessárias em produção:

| Variável         | Padrão (dev)                         | Descrição                      |
|------------------|--------------------------------------|--------------------------------|
| `DB_USERNAME`    | `socketchat`                            | Usuário do PostgreSQL          |
| `DB_PASSWORD`    | `socketchat`                            | Senha do PostgreSQL            |
| `JWT_SECRET`     | *(secret de dev — TROQUE!)*          | Chave HMAC (mín. 32 chars)     |
| `JWT_EXPIRATION` | `3600`                               | Validade do token em segundos  |

---

## Como rodar localmente

```bash
# Subir o PostgreSQL (docker)
docker run -d --name socketchat-pg \
  -e POSTGRES_USER=socketchat \
  -e POSTGRES_PASSWORD=socketchat \
  -e POSTGRES_DB=socketchat_auth \
  -p 5432:5432 postgres:16

# Rodar o servidor (porta 8081)
./mvnw spring-boot:run
```

## Testes

```bash
./mvnw test
```

Os testes usam H2 in-memory — nenhuma dependência externa necessária.

---

## Integração com websocket-server

O `websocket-server` deve, ao receber uma conexão WebSocket, chamar:

```
POST http://auth-server:8081/auth/validate
Authorization: Bearer <token enviado pelo cliente>
```

Se `valid: true`, aceita a conexão e usa `username` / `role` para autorização.
