# Seguranca

## Monorepo

O repositorio foi organizado em monorepo com `backend/`, `frontend/` e `docs/`. Essa separacao nao altera as exigencias de seguranca, mas facilita a evolucao independente das aplicacoes e o uso do Railway com servicos isolados.

O sistema tratara dados pessoais e relacionados a saude. Requisitos de LGPD, base legal, retencao, eliminacao, direitos de titulares, transferencia internacional e politicas de acesso precisam de validacao posterior pelos responsaveis juridicos e pelo DPO. Este documento nao substitui essa avaliacao.

## Implementado agora

- `GET /api/health` e publico. Exames mantem as regras atuais. Atendimento exige `ROLE_NURSING` para criar e alterar dados de enfermagem e `ROLE_DOCTOR` para alterar dados medicos; a leitura exige um desses dois roles.
- A configuracao atual nao possui autenticacao nem emissao de roles. Portanto, todas as rotas de Atendimento ficam negadas ate a integracao de identidade; nao existe fallback de autorizacao no frontend.
- DTOs e rotas de alteracao de enfermagem e medicina sao separados. A enfermagem nao recebe campos medicos em seu PATCH, e o medico nao pode alterar o responsavel original de enfermagem.
- `createdAt`, `createdBy`, `updatedAt` e `updatedBy` sao registrados no atendimento. Isso nao substitui uma trilha imutavel por campo, ainda pendente.
- API sem formulario de login, HTTP Basic ou criacao de sessao nesta fase.
- Configuracao por variaveis de ambiente e `.env` ignorado pelo Git.
- Profile padrao sem banco e profile `dev` com usuario de aplicacao configuravel.
- PostgreSQL nao e exposto por configuracao de producao nesta base.
- Hibernate configurado para validar schema no profile com banco; Flyway controla a evolucao do schema.
- As operacoes de Atendimento nao registram dados pessoais ou clinicos em logs. Os dados clinicos persistidos exigem revisao de retencao e auditoria antes de uso operacional.
- A aplicacao respeita `PORT` do ambiente e evita hardcode de portas fixas. Isso e essencial para o deploy em Railway.
- Ao receber `DATABASE_URL` em formato `postgresql://` ou `postgres://`, a app converte internamente para `jdbc:postgresql://` antes de conectar. Isso reduz risco de falha de integracao com a Railway sem expor secrets no Git.

## Planejado para proximas etapas

- HTTPS em producao, cookies `Secure`, `HttpOnly` e `SameSite`, com CSRF avaliado conforme o mecanismo de sessao escolhido.
- RBAC no backend, detalhes de autorizacao e possivel MFA.
- Senhas com algoritmo adequado, protecao contra brute force e rate limiting.
- CORS restritivo, headers de seguranca e protecao contra XSS.
- Validacao de entrada em DTOs e queries parametrizadas ou JPA para reduzir risco de injecao SQL.
- Gestao de secrets por secret manager, principio do menor privilegio, banco privado e backups testados.
- Auditoria de operacoes criticas e politica de logs sem dados sensiveis.
- Integrar o provedor de identidade e mapear perfis reais para `ROLE_NURSING` e `ROLE_DOCTOR` antes de habilitar usuarios.
- Persistir Employee e Company no backend (ou integrar o cadastro oficial) antes de tratar a selecao atual, que e somente demonstrativa, como fonte operacional.
- Politicas de retencao, armazenamento de documentos e resposta a incidentes.

Nenhum token deve ser armazenado em `localStorage`. Credenciais e dados clinicos nao devem ser adicionados a logs ou mensagens de erro sem necessidade operacional e autorizacao apropriada.
