# Arquitetura

## Monorepo

O repositorio usa a estrutura de monorepo:

- `backend/` contem a aplicacao Spring Boot
- `frontend/` contem o futuro frontend React + TypeScript + Vite
- `docs/` armazena a documentacao compartilhada do projeto

A separacao e intencional: backend e frontend sao aplicacoes isoladas dentro do mesmo repositorio, com responsabilidades distintas e pipelines independentes.

## Visao geral

O projeto e um monolito modular para gestao de exames ocupacionais. O backend concentra regras de negocio, autorizacao, auditoria e acesso aos dados. Um frontend React com TypeScript sera introduzido em etapa futura como consumidor da API REST.

```mermaid
flowchart LR
    UI[Frontend React futuro] --> API[Spring Boot REST API]
    API --> DB[(PostgreSQL)]
    API --> DOC[Documentos futuros]
    API --> AUD[Auditoria futura]
```

## Backend

Java 21 e Spring Boot estruturam a API. Os modulos sao organizados por dominio, evitando camadas globais como `controller`, `service` e `repository` para todo o sistema. Cada modulo passara a conter seus proprios adaptadores HTTP, aplicacao, dominio e persistencia quando houver necessidade real.

| Modulo | Responsabilidade futura |
| --- | --- |
| `auth` | Identidade, sessoes, perfis e autorizacao. |
| `company` | Empresas contratantes. |
| `employee` | Cadastro e historico de empregados. |
| `technician` | Tecnicos responsaveis e seus vinculos. |
| `examination` | Fluxo comum e tipos de exame. |
| `document` | Formularios, templates e futuras exportacoes. |
| `audit` | Rastreabilidade de operacoes relevantes. |
| `shared` | Componentes transversais, com uso deliberado para evitar acoplamento indevido. |

Nesta fase, apenas `health` possui comportamento executavel. Os demais modulos sao marcados por documentacao de pacote para sinalizar os limites arquiteturais sem antecipar implementacoes.

## Persistencia e migrations

PostgreSQL sera o banco principal. Flyway e a unica estrategia prevista para evoluir o schema: cada mudanca futura deve ser uma migration versionada em `src/main/resources/db/migration`. Hibernate deve validar o schema no profile com banco; nao deve criar ou apagar tabelas automaticamente.

O profile padrao `local` nao exige banco. O profile `dev` conecta ao PostgreSQL e executa Flyway. Ainda nao existem tabelas de negocio.

## Comunicacao e documentos

A API sera REST e recebera dados em DTOs, com Bean Validation no backend. Entidades persistentes nao serao expostas diretamente. A estrategia de documentos devera preservar a versao de cada template e permitir rastreabilidade de geracao; armazenamento, PDF e assinatura digital seguem em aberto.

## Seguranca e auditoria

O endpoint publico atual e somente `GET /api/health`. A configuracao de seguranca nega os demais caminhos ate a proxima fase definir autenticacao e RBAC. Dados pessoais e de saude nao devem aparecer em logs ou mensagens de excecao. Operacoes importantes serao auditaveis quando os modulos correspondentes forem implementados.

## Deploy e ambiente

Para compatibilidade com Railway, a aplicacao usa a variavel de ambiente `PORT` como porta HTTP, mantendo o default local em `8080`. O arquivo Dockerfile e os perfis Spring foram ajustados para permitir a mesma imagem operar tanto em localhost quanto na plataforma.

```mermaid
flowchart LR
    GH[GitHub] --> RAILWAY[Railway]
    RAILWAY --> APP[Spring Boot app]
    RAILWAY --> PG[(PostgreSQL managed)]
    APP -->|private network| PG
    APP -->|HTTP /api/health| H[Railway health check]
```

O banco permaneceu privado e nao e exposto em repositório. A configuracao local continua via Docker Compose. A producao ainda e uma base de fundacao e nao um ambiente definitivo para dados reais.
