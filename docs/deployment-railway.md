# Deploy na Railway

## Visao geral

Este projeto foi preparado para seguir um fluxo simples e seguro de deploy, sem introduzir infraestrutura adicional fora do necessario para a etapa inicial.

```mermaid
flowchart LR
    GH[GitHub repository] --> RAILWAY[Railway service]
    RAILWAY --> APP[Spring Boot container]
    RAILWAY --> PG[(PostgreSQL managed)]
    APP -->|private network| PG
    APP -->|HTTP /api/health| H[Health check]
```

## Arquitetura de deploy

- O GitHub e a origem do codigo.
- A Railway detecta a nova versao e executa o build do Dockerfile.
- O Spring Boot fica responsavel por atender a API e o health check.
- O PostgreSQL permanece privado e acessado por variaveis de ambiente.
- A aplicacao publica apenas a rota HTTP e o endpoint `/api/health` para verificacao.

## Porta da aplicacao

A plataforma define dinamicamente a variavel `PORT`. A aplicacao usa a seguinte regra:

```yaml
server:
  port: ${PORT:8080}
```

Isso garante que, em desenvolvimento local, a porta continue em `8080`, enquanto a Railway usa a porta atribuida pelo ambiente. O endpoint `/api/health` continua simples e sem dependencia de negocio.

## Banco de dados

A Railway fornece `DATABASE_URL` como URI PostgreSQL. O processador da aplicacao interpreta a URI e monta uma URL JDBC sem userinfo; usuario e senha sao passados separadamente ao datasource. Isso evita que `usuario:senha@` seja interpretado pelo driver como parte do hostname.

A estrategia usa:

- `DATABASE_URL` como entrada da plataforma
- `JDBC_DATABASE_URL` como alias opcional para uma URL JDBC ja formada
- `spring.datasource.url` preenchida com URL normalizada
- `PGUSER`/`PGPASSWORD` opcionais para substituir as credenciais contidas na URI
- Flyway continuando como autoridade do schema

A solucao e simples e evita hardcoded secrets no codigo.

## Variaveis necessarias

No repositorio, o modelo de ambiente e `.env.example`.

Exemplo:

```bash
SPRING_PROFILES_ACTIVE=dev
PORT=8080
DATABASE_URL=jdbc:postgresql://localhost:5432/occupational_exams
JDBC_DATABASE_URL=jdbc:postgresql://localhost:5432/occupational_exams
DB_HOST=localhost
DB_PORT=5432
DB_NAME=occupational_exams
DB_USERNAME=occupational_app
DB_PASSWORD=local-development-only
```

Na Railway, a variavel `DATABASE_URL` e provida pela referencia do servico PostgreSQL. Nao e necessario versionar qualquer valor real no Git.

## Health check

A Railway deve monitorar:

```text
GET /api/health
```

Resposta esperada:

```json
{"status":"UP"}
```

A rota e publica e nao depende de autenticacao, login ou dados de negocio.

## Fluxo operacional

1. O desenvolvedor publica no GitHub.
2. A Railway detecta a nova versao.
3. A imagem Docker e criada.
4. O Spring Boot inicia com a porta da plataforma.
5. A Railway valida `GET /api/health` com HTTP 2xx.
6. O servico fica disponivel em um dominio publico temporario.

## Passos manuais no Railway

1. Criar um projeto na Railway.
2. Criar um servico PostgreSQL no projeto.
3. Criar um servico da aplicacao a partir do repositorio GitHub e configurar:
  - **Root Directory:** `/backend`
  - **Builder:** `Dockerfile`
  - **Dockerfile Path:** `Dockerfile`
  - **Start Command:** deixar vazio para usar o `ENTRYPOINT` do Dockerfile.
4. Conectar a aplicacao ao Postgres usando a referencia `DATABASE_URL` do servico de banco.
5. Definir a variavel de ambiente `PORT` somente se a plataforma exigir explicitamente; normalmente ela ja e definida pelo runtime.
6. Confirmar health check em `/api/health`.
7. Usar o dominio publico temporario da Railway para validar o ambiente.

## Limites desta fase

Esta etapa e preparatoria. Ainda nao existem autenticao, empregados, tecnicos, exames, documentos, PDF, assinatura digital, RBAC completo ou dados reais. O objetivo e proporcionar uma base segura e funcional de deploy, nao um ambiente de producao definitivo.

## Troubleshooting

- Se o log do Railpack listar `backend/`, `frontend/` e `docs/` e terminar com `could not determine how to build the app`, o servico esta usando a raiz do monorepo. Ajustar **Root Directory** para `/backend` e **Builder** para `Dockerfile`; o Dockerfile existente em `backend/Dockerfile` compila e inicia a API. Nao e necessario criar `start.sh`.
- Se o app nao iniciar: verificar se a porta foi definida e se `PORT` foi usada corretamente.
- Se o banco falhar: confirmar que `DATABASE_URL` esta presente e valida.
- Se o build falhar no Docker: verificar se a imagem base Java 21 e compativel e se o Maven Wrapper foi incluído.
- Se o health check falhar: verificar se `/api/health` esta retornando `200` e sem autenticacao obrigatoria.
