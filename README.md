# demo2

## Como inicializar o projeto

1. Configure o `.env` na raiz (não vai pro GitHub). Se não existir, crie com:
   ```
   DB_HOST=localhost
   DB_PORT=5432
   DB_NAME=demo2
   DB_USERNAME=demo2
   DB_PASSWORD=demo2
   ANTHROPIC_API_KEY=
   GOOGLE_CLIENT_ID=
   GOOGLE_CLIENT_SECRET=
   FRONT_URL=http://localhost:3000
   COOKIE_SO_EM_HTTPS=true
   ```
2. Crie as chaves que assinam os tokens (só na primeira vez; a pasta `chaves` não vai pro GitHub):
   ```bash
   mkdir -p chaves
   openssl genpkey -algorithm RSA -pkeyopt rsa_keygen_bits:2048 -out chaves/privada.pem
   openssl rsa -in chaves/privada.pem -pubout -out chaves/publica.pem
   ```
3. Suba o Postgres (o `docker compose` já lê o `.env` sozinho):
   ```bash
   docker compose up -d
   ```
4. Exporte as variáveis pro shell antes de rodar a aplicação (o Maven não lê `.env` sozinho):
   ```bash
   export $(grep -v '^#' .env | xargs)
   ```
5. Suba a aplicação:
   ```bash
   mvn spring-boot:run
   ```

A API sobe em `http://localhost:8080`.

> Use o `atalhos.md` (também fora do GitHub) pra anotar comandos, credenciais de teste etc.

## Banco de dados (PostgreSQL)

Credenciais (vêm do `.env`, com esses valores como padrão se ele não existir):

| Campo    | Valor   |
|----------|---------|
| Host     | localhost |
| Porta    | 5432    |
| Banco    | demo2   |
| Usuário  | demo2   |
| Senha    | demo2   |

### Acessar pelo terminal

```bash
docker exec -it demo2-postgres psql -U demo2 -d demo2
```

```sql
\dt            -- lista as tabelas
\d nome_tabela -- descreve uma tabela
\q             -- sai
```

### Acessar pelo pgAdmin

Registre um novo Server com **Host** `localhost`, **Port** `5432`, **Maintenance database** `demo2`, **Username**/**Password** `demo2`. As tabelas ficam em `Databases → demo2 → Schemas → public → Tables`.

## Autenticação

O login usa o **email + senha** de um admin ou usuário já cadastrado e devolve dois tokens:

- **Access token** (15 minutos): vem no corpo da resposta. Envie em toda chamada, no cabeçalho `Authorization: Bearer <token>`.
- **Refresh token** (7 dias): vai em um cookie que o JavaScript não lê. Serve só para pedir um access token novo, e cada um funciona uma única vez.

| Rota | O que faz |
|------|-----------|
| `POST /auth/login` | recebe `{"email": "...", "senha": "..."}` e devolve os tokens (limite: 5/min por IP) |
| `POST /auth/refresh` | usa o cookie para devolver um access token novo |
| `POST /auth/logout` | cancela o refresh token e apaga o cookie |
| `GET /auth/me` | devolve quem está logado |
| `GET /oauth2/authorization/google` | abre o login com Google; no fim, volta para o `FRONT_URL` (se der errado, com `?erro=google`) |

No Postman, faça o login, copie o `accessToken` e use em **Authorization → Bearer Token**. Para testar o `/auth/refresh` em `http`, coloque `COOKIE_SO_EM_HTTPS=false` no `.env`.

| Rota                              | Acesso                          |
|------------------------------------|----------------------------------|
| `POST /admin/criar`                | público                          |
| `POST /user/criar`                 | público                          |
| `GET /admin`                       | autenticado, role `USER` ou `ADMIN` |
| `DELETE /admin/{id}`               | autenticado, role `ADMIN`        |
| `GET /user`                        | autenticado, role `ADMIN`        |
| `DELETE /user/{id}`                | autenticado, role `ADMIN`        |
| `GET /log`, `GET /log/usuario/{id}`| autenticado, role `ADMIN`        |

## Erros

Todo erro da API volta em JSON, no mesmo formato. A mensagem para mostrar à pessoa fica em `detail`:

```json
{
    "title": "Not Found",
    "status": 404,
    "detail": "Usuário não encontrado com id: 9"
}
```

| Status | Quando acontece |
|--------|-----------------|
| `400` | dado inválido ou JSON mal escrito. No login, o campo `erros` diz qual campo está errado |
| `401` | email ou senha errados, ou token faltando, vencido ou inválido |
| `403` | está logado, mas não tem permissão |
| `404` | o registro ou a rota não existe |
| `409` | o dado já existe em outro cadastro ou está em uso |
| `429` | muitas requisições em pouco tempo |
| `500` | erro inesperado. Os detalhes aparecem só no log da aplicação |

Os erros são tratados em `exception/TratadorDeErros.java`, então os controllers não precisam de `try/catch`.

## Testando os endpoints pelo Postman

URL base: `http://localhost:8080`.

### CPFs válidos para teste

Cada CPF só pode ser usado uma vez (campo único no banco). Use um diferente a cada requisição de criação:

```
960.013.389-14
816.184.959-50
161.559.407-89
083.863.794-99
104.332.181-00
475.255.341-44
310.341.316-56
026.542.351-14
```

Para testar CPF inválido, use `111.111.111-11` (dígitos repetidos, rejeitado antes mesmo do cálculo dos verificadores).

### Telefones válidos para teste

Telefone também é único no banco (10 ou 11 dígitos, DDD + número). Use um diferente a cada requisição de criação:

```
(11) 91234-5678
(21) 92345-6789
(31) 93456-7890
(41) 94567-8901
(51) 95678-9012
(61) 96789-0123
(71) 97890-1234
(81) 98901-2345
```

Para testar telefone inválido, use `(11) 1234` (menos de 10 dígitos).

### Criar admin — `POST /admin/criar`

- **Headers**: `Content-Type: application/json`
- **Body** (raw/JSON):

```json
{
    "nome": "Admin Teste",
    "email": "admin@teste.com",
    "cpf": "529.982.247-25",
    "senha": "Senha@123",
    "telefone": "(11) 98765-4321"
}
```

Regras de validação (retornam `400` com mensagem se falharem, ou `409` se o dado já estiver em uso):
- `senha`: mínimo 8 caracteres, com maiúscula, minúscula, número e caractere especial — e não pode já estar em uso por **nenhum** admin ou user cadastrado.
- `nome`, `email`, `cpf`, `telefone`: validados na entidade (e-mail precisa ter formato válido, CPF precisa ter dígitos verificadores corretos, telefone precisa ter 10 ou 11 dígitos).

Resposta de sucesso (`200`): `"Admin Admin Teste criado com sucesso!"`

> Limite de requisições (rate limiting): 5/min por IP nesse endpoint.

### Listar admins — `GET /admin`

- **Authorization**: Bearer Token (access token de um admin ou user já cadastrado)

| Parâmetro | Exemplo    | Observação                           |
|-----------|------------|---------------------------------------|
| `page`    | `0`        | página (começa em 0). Padrão: `0`     |
| `size`    | `10`       | itens por página. Padrão: `10`        |
| `sort`    | `nome,asc` | campo e direção. Padrão: `nome,asc`   |

Campos aceitos em `sort`: `id`, `nome`, `email`, `cpf`, `telefone`, `ativo`. Qualquer outro campo retorna `400`.

Exemplo de URL completa: `http://localhost:8080/admin?page=0&size=5&sort=email,desc`

> Limite de requisições: 20/min por IP nesse endpoint.

### Deletar admin — `DELETE /admin/{id}`

- **Authorization**: Bearer Token (access token de um admin)
- Não deixa deletar o último admin cadastrado.

### Criar usuário — `POST /user/criar`

- **Headers**: `Content-Type: application/json`
- **Body** (raw/JSON):

```json
{
    "nome": "Usuario Teste",
    "email": "usuario@teste.com",
    "cpf": "529.982.247-25",
    "senha": "Senha@123",
    "telefone": "(11) 98765-4321"
}
```

Mesmas regras de validação do `POST /admin/criar`.

Resposta de sucesso (`200`): `"Usuário Usuario Teste criado com sucesso!"`

### Listar usuários — `GET /user`

- **Authorization**: Bearer Token (access token de um admin)
- Mesmos parâmetros de paginação do `GET /admin` (`page`, `size`, `sort`), com `sort` padrão `nome,asc`.

### Deletar usuário — `DELETE /user/{id}`

- **Authorization**: Bearer Token (access token de um admin)

### Logs de ações — `GET /log` e `GET /log/usuario/{id}`

- **Authorization**: Bearer Token (access token de um admin)
- `GET /log`: lista todos os atos (admin + user) ordenados do mais recente pro mais antigo.
- `GET /log/usuario/{id}?tipo=ADMIN` ou `?tipo=USER`: lista os atos de uma pessoa específica.