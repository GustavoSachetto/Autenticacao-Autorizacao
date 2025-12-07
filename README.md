# Autenticacao

Um serviço de autenticação moderno e robusto com login em duas etapas (código de autorização por e-mail + challenge token), emissão de `access token` (JWT) e `refresh token`, autocadastro, reset de senha e logout seguro.

## Visão Geral
- Fluxo de login em 2 etapas: senha válida → recebe `authorizationCode` por e-mail + `challengeToken` → conclui login → recebe `accessToken` (JWT) e `refreshToken` em cookie `HttpOnly`.
- Renovação de sessão: usa `Authorization: Bearer <jwt>` + cookie `refreshToken` para obter novos tokens e atualizar o cookie com TTL consistente.
- Autocadastro por e-mail com token de conclusão e política de senha segura.
- Reset de senha com token enviado por e-mail, revogando sessões anteriores.
- Proteção de endpoints de aplicação com JWT e limite de dispositivos ativos por usuário.

## Tecnologias
- Java 21, Spring Boot 3.5
- Spring Security, Web, Validation, Data JPA
- JWT via `jjwt`
- OpenAPI/Swagger (`springdoc`)
- PostgreSQL (produção) e H2 (testes)
- Lombok
- YAUAA (detecção de agente do usuário)

## Configuração
Arquivo `src/main/resources/application.properties`:
- `server.servlet.context-path=/api`
- JWT: `security.jwt.secret=${JWT_SECRET}`
- Banco: `spring.datasource.url=${DB_URL}`, `spring.datasource.username=${DB_USER}`, `spring.datasource.password=${DB_PASSWORD}`
- Expirações: `auth.challenge.expires-minutes`, `auth.access.expires-minutes`, `auth.refresh.expires-days`, `auth.register.expires-minutes`, `auth.password_reset.expires-minutes`
- CORS: `security.cors.*`

Defina as variáveis de ambiente:
- `JWT_SECRET`
- `DB_URL` (ex.: `jdbc:postgresql://localhost:5432/autenticacao`)
- `DB_USER`
- `DB_PASSWORD`

## Como Rodar
1. Pré-requisitos: `Java 21`, `Maven` e um banco PostgreSQL disponível.
2. Instale dependências e suba a aplicação:
   - `mvn spring-boot:run`
   - ou
   - `mvn clean package` e `java -jar target/autenticacao-0.0.1-SNAPSHOT.jar`
3. Documentação interativa:
   - Swagger UI: `http://localhost:8080/api/swagger-ui.html`
   - OpenAPI JSON: `http://localhost:8080/api/v3/api-docs`

## Endpoints Principais
Contexto base: `/api`
- `POST /auth/login` — inicia login, retorna `challengeToken` e envia `authorizationCode` por e-mail.
- `POST /auth/login/complete` — conclui login com `challengeToken` + `authorizationCode`, retorna `accessToken` e seta cookie `refreshToken` (`HttpOnly`, `Secure`, `SameSite=Strict`).
- `POST /auth/login/refresh` — renova tokens usando `Authorization: Bearer <jwt>` + cookie `refreshToken`.
- `POST /auth/logout` — revoga o `access token` e o `refresh token` do cookie.
- `POST /auth/register` — autocadastro com e-mail e nome.
- `POST /auth/register/complete` — conclusão de cadastro com `token` + nova `senha`.
- `POST /auth/password/reset` — solicita e-mail com token para reset.
- `POST /auth/password/reset/complete` — redefine a senha com `token`.

## Fluxo de Autenticação (rápido)
1) Iniciar login
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"acesso":"user@exemplo.com","senha":"MinhaSenhaForte123!"}'
# Resposta: { "challengeToken": "..." } e um código de autorização é enviado por e-mail
```
2) Concluir login (use o `challengeToken` e o código recebido por e-mail)
```bash
curl -X POST http://localhost:8080/api/auth/login/complete \
  -H "Content-Type: application/json" \
  -d '{"challengeToken":"...","authorizationCode":"123456"}'
# Resposta: { "accessToken": "jwt..." } e cookie HttpOnly `refreshToken` é definido
```
3) Renovar tokens
```bash
curl -X POST http://localhost:8080/api/auth/login/refresh \
  -H "Authorization: Bearer <access_jwt_expirado_ou_valido>" \
  --cookie "refreshToken=<valor_do_cookie>"
# Resposta: novo access token e novo cookie refresh
```
4) Logout
```bash
curl -X POST http://localhost:8080/api/auth/logout \
  -H "Authorization: Bearer <access_jwt>" \
  --cookie "refreshToken=<valor_do_cookie>"
# Resposta: 204 e cookie de refresh é apagado
```

## Dicas de Desenvolvimento
- Testes: `mvn test`
- Banco: em dev, você pode apontar para um Postgres local com `spring.jpa.hibernate.ddl-auto=update` para criar/atualizar tabelas automaticamente.
- Segurança: não exponha `JWT_SECRET`. Tokens são emitidos com `HttpOnly`, `Secure` e `SameSite=Strict` no cookie de refresh.

## Estrutura
- Aplicação: `src/main/java/com/sachetto/autenticacao/AutenticacaoApplication.java`
- Controlador: `src/main/java/com/sachetto/autenticacao/controller/auth/AuthController.java`
- Serviços: `src/main/java/com/sachetto/autenticacao/service/auth/*`
- Repositórios: `src/main/java/com/sachetto/autenticacao/repository/auth/*`
- DTOs/Validações: `src/main/java/com/sachetto/autenticacao/dto/*`, `src/main/java/com/sachetto/autenticacao/validation/*`

Bom código e boas autenticações!
