# Desenvolvimento

## Modos de execucao

O profile `local` e usado por padrao e executa a API sem criar conexao com banco. Use-o para desenvolvimento da camada HTTP e execucao rapida de testes.

O profile `dev` usa PostgreSQL e Flyway. Antes de inicia-lo, suba o banco:

```bash
cp .env.example .env
docker compose up -d postgres
SPRING_PROFILES_ACTIVE=dev ./mvnw spring-boot:run
```

## Migrations

Crie todas as evolucoes de schema em `src/main/resources/db/migration` com nomes versionados, por exemplo `V1__create_company_table.sql`. Nunca use `ddl-auto=create` ou `create-drop` como estrategia de ambiente persistente. Cada migration aplicada deve ser imutavel; uma correcao posterior merece uma nova migration.

## Testes e verificacoes

```bash
./mvnw test
./mvnw verify
curl http://localhost:8080/api/health
```

Os testes atuais verificam o carregamento do contexto e o contrato do health check. Toda nova regra de negocio deve receber testes proporcionais ao seu risco e efeito sobre dados sensiveis.

## Convencoes

Use ingles no codigo, `PascalCase` em classes, `camelCase` em metodos e variaveis e `UPPER_SNAKE_CASE` para constantes. Prefira classes pequenas e coesas, DTOs separados de entidades e organizacao por modulo de dominio. Evite classes genericas sem responsabilidade explicita, como `Utils`, `Helper` ou `Manager`.
