# Toxicologico

Monorepo para gestao e digitalizacao de exames ocupacionais, organizado em aplicacoes isoladas para backend e frontend, com documentacao compartilhada e infraestrutura local de desenvolvimento.

## Estrutura do repositorio

```text
Toxicologico/
├── backend/
│   ├── src/
│   ├── pom.xml
│   ├── mvnw
│   ├── mvnw.cmd
│   ├── .mvn/
│   ├── Dockerfile
│   └── .env.example
├── frontend/
│   └── README.md
├── docs/
│   ├── architecture.md
│   ├── decisions.md
│   ├── development.md
│   ├── requirements.md
│   ├── roadmap.md
│   ├── security.md
│   └── deployment-railway.md
├── compose.yaml
├── .gitignore
├── README.md
└── .devcontainer/
```

## Monorepo

Este repositorio usa a estrategia de monorepo:

- `backend/` = aplicacao Java/Spring Boot
- `frontend/` = futuro frontend React + TypeScript + Vite
- `docs/` = arquitetura, seguranca, roadmap e desenvolvimento

A aplicacao backend e a futura aplicacao frontend sao projetos separados dentro do mesmo repositorio, mas com evolucao independente.

## Backend

O backend continua sendo a aplicacao executavel da fase atual. Ele usa Java 21, Spring Boot 4.1.1, Maven Wrapper, PostgreSQL, Flyway e health check REST em `/api/health`.

### Executar backend localmente

```bash
cd backend
./mvnw test
./mvnw spring-boot:run
```

Em outro terminal:

```bash
curl http://localhost:8080/api/health
```

Resposta esperada:

```json
{"status":"UP"}
```

### Executar PostgreSQL local

Na raiz do repositorio:

```bash
docker compose up -d postgres
```

Para iniciar o backend com PostgreSQL:

```bash
cd backend
SPRING_PROFILES_ACTIVE=dev ./mvnw spring-boot:run
```

## Frontend

A pasta `frontend/` foi criada como espaco para o futuro frontend, ainda sem implementacao. Neste momento ela contem apenas a documentacao inicial das regras e do objetivo da aplicacao.

## Deploy no Railway

A estrutura de deploy e a seguinte:

```text
Railway Project
├── Backend
│   └── Root Directory: /backend
├── Frontend
│   └── Root Directory: /frontend
└── PostgreSQL
```

O backend continua preparado para usar `PORT` dinamico e `DATABASE_URL` do provedor de banco. O frontend ainda nao foi implementado e sera adicionado em uma etapa posterior.

## Qualidade e validacao

```bash
cd backend
./mvnw clean verify
```

## Documentacao

Consulte os documentos em `docs/` para arquitetura, seguranca, requisitos, roadmap e desenvolvimento.

## Observacao

Esta fase e de reorganizacao estrutural do monorepo e preparacao para operacao em Railway. Nao ha implementacao de CRUD, autenticacao, exames, documentos ou frontend funcional.
