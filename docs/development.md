# Desenvolvimento

## Monorepo

O projeto esta organizado como monorepo:

- `backend/` para o Spring Boot
- `frontend/` para o futuro React + TypeScript + Vite
- `docs/` para documentacao compartilhada

Os comandos de desenvolvimento do backend devem ser executados a partir de `backend/`.

## Modos de execucao

O profile `local` e usado por padrao e executa a API sem criar conexao com banco. Use-o para desenvolvimento da camada HTTP e execucao rapida de testes.

O profile `dev` usa PostgreSQL e Flyway. Antes de inicia-lo, suba o banco:

```bash
cp .env.example .env
docker compose up -d postgres
SPRING_PROFILES_ACTIVE=dev ./mvnw spring-boot:run
```

Para a execucao em Railway, a aplicacao usa `PORT` quando a plataforma fornece um valor. Em desenvolvimento local, o padrao continua sendo `8080`.

## Migrations

Crie todas as evolucoes de schema em `src/main/resources/db/migration` com nomes versionados, por exemplo `V1__create_company_table.sql`. Nunca use `ddl-auto=create` ou `create-drop` como estrategia de ambiente persistente. Cada migration aplicada deve ser imutavel; uma correcao posterior merece uma nova migration.

## Banco e url de conexao

A aplicacao aceita `DATABASE_URL`, `JDBC_DATABASE_URL`, as variaveis `PGUSER`/`PGPASSWORD` e os fallbacks locais `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USERNAME` e `DB_PASSWORD`.

Para URLs `postgres://` e `postgresql://`, o processador separa host, porta, database e parametros da URL JDBC e extrai usuario/senha para as propriedades do datasource. `PGUSER` e `PGPASSWORD` tem precedencia, seguidas por `DB_USERNAME`/`DB_PASSWORD` e pelas credenciais da URL. Assim, o userinfo nunca e usado como hostname. O profile `preview` pode usar a mesma `DATABASE_URL` sem precisar de um arquivo de profile proprio.

## Testes e verificacoes

```bash
./mvnw test
./mvnw verify
curl http://localhost:8080/api/health
```

Os testes verificam o carregamento do contexto, o contrato do health check e as regras principais dos atendimentos. Toda nova regra de negocio deve receber testes proporcionais ao seu risco e efeito sobre dados sensiveis.

## Atendimento ambulatorial/emergencia

O modulo usa a migration `V2__create_ambulatory_emergency_attendances.sql` e as rotas `/api/attendances`. Os PATCHs `/nursing` e `/medical` separam os campos de cada papel. Execute `./mvnw test` em `backend/` e `npm run build` em `frontend/`.

O frontend de empregados e empresas ainda usa dados em memoria no navegador; esses cadastros nao sao persistidos no PostgreSQL. Atendimento persiste seus registros e snapshots, mas a origem de Employee/Company precisa ser integrada antes do uso real. A impressao gera PDF pelo navegador a partir do registro salvo; nao grava um artefato PDF no servidor. Sem autenticacao configurada, as rotas protegidas nao podem ser usadas pela interface.

## Convencoes

Use ingles no codigo, `PascalCase` em classes, `camelCase` em metodos e variaveis e `UPPER_SNAKE_CASE` para constantes. Prefira classes pequenas e coesas, DTOs separados de entidades e organizacao por modulo de dominio. Evite classes genericas sem responsabilidade explicita, como `Utils`, `Helper` ou `Manager`.
