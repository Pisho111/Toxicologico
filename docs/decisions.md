# Decisoes Arquiteturais

## Monorepo

A estrutura do repositorio foi decidida como monorepo:

- `backend/` para o Spring Boot
- `frontend/` para o futuro React + TypeScript
- `docs/` para material tecnico e operacional

Esta decisao facilita a evolucao paralela e a separacao de ambientes de deploy na Railway.

| Decisao | Status e justificativa |
| --- | --- |
| Java 21 | Decidida. Versao LTS para o backend. |
| Spring Boot 4.1.1 | Decidida. Base atual do framework para a API. |
| Maven | Decidida. Maven Wrapper torna o build reproduzivel. |
| PostgreSQL | Decidida como banco principal. |
| Flyway | Decidida para migrations versionadas e rastreaveis. |
| Monolito modular | Decidida para manter limites de dominio sem custo operacional de microservicos. |
| REST | Decidida para comunicacao entre futuro frontend e backend. |
| Docker e Codespaces | Decididos para desenvolvimento consistente. |
| React e TypeScript | Decididos para o frontend futuro, fora do escopo atual. |
| Multiplos tipos de exame | Arquitetura preparada, sem entidades ou regras antecipadas. |
| Railway | Possibilidade inicial de hospedagem, ainda nao configurada. |

## Em aberto

- Plataforma e regiao finais de hospedagem.
- Politica de retencao e eliminacao de dados.
- Assinatura digital.
- Armazenamento e ciclo de vida de documentos.
- Politica de backup e restauracao.
- MFA.
- Detalhes de autorizacao e matriz de perfis.

Esses pontos devem ser decididos com as partes responsaveis antes de virarem codigo ou configuracao de producao.
