# Arquitetura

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

## Ambientes e producao futura

O Codespaces oferece Java 21, Maven e Docker. Docker Compose sobe somente PostgreSQL para desenvolvimento. O Dockerfile empacota o backend para futura execucao em container, mas nao configura deploy. Railway e uma opcao inicial a avaliar, sem decisao de producao nesta fase.
