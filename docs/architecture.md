# Arquitetura

## Monorepo

O repositorio usa a estrutura de monorepo:

- `backend/` contem a aplicacao Spring Boot
- `frontend/` contem o futuro frontend React + TypeScript + Vite
- `docs/` armazena a documentacao compartilhada do projeto

A separacao e intencional: backend e frontend sao aplicacoes isoladas dentro do mesmo repositorio, com responsabilidades distintas e pipelines independentes.

## Visao geral

O projeto e um monolito modular para gestao de exames ocupacionais e atendimentos ambulatoriais/de emergencia. O backend concentra regras de negocio, autorizacao, auditoria e acesso aos dados; o frontend React/TypeScript consome a API REST.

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
| `attendance` | Ficha compartilhada por enfermagem e medico, com snapshots e dados clinicos separados por permissao. |
| `document` | Formularios, templates e futuras exportacoes. |
| `audit` | Rastreabilidade de operacoes relevantes. |
| `shared` | Componentes transversais, com uso deliberado para evitar acoplamento indevido. |

`examination` e `attendance` possuem persistencia propria. Employee e Company ainda nao possuem entidades ou APIs no backend; os atendimentos preservam os identificadores de origem e snapshots sem depender de uma FK para cadastros inexistentes.

## Persistencia e migrations

PostgreSQL e o banco principal. Flyway e a unica estrategia para evoluir o schema: cada mudanca deve ser uma migration versionada em `src/main/resources/db/migration`. Hibernate valida o schema no profile com banco; nao cria ou apaga tabelas automaticamente. A migration V2 cria `ambulatory_emergency_attendances`, com sinais vitais em colunas separadas, snapshots e indexes por empregado, empresa, data e status.

O profile padrao `local` nao exige banco. O profile `dev` conecta ao PostgreSQL e executa Flyway. Ainda nao existem tabelas de negocio.

## Comunicacao e documentos

A API e REST e recebe/retorna DTOs; entidades persistentes nao sao expostas diretamente. Atendimento tem endpoints de enfermagem e medicina distintos. Sua ficha de impressao usa os snapshots retornados pela API e pode ser salva como PDF pelo dialogo de impressao do navegador; nao ha PDF armazenado no servidor nem assinatura digital.

## Seguranca e auditoria

`GET /api/health` e publico. Atendimento exige `ROLE_NURSING` para criacao e alteracoes de enfermagem; `ROLE_DOCTOR` para alteracoes medicas; ambos podem ler. Como nao ha autenticacao configurada, as rotas de Atendimento permanecem negadas ate que o provedor de identidade emita esses roles. `createdBy` e `updatedBy` registram o principal autenticado, mas ainda nao existe trilha imutavel por campo.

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
