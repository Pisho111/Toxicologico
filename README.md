# Occupational Exams

Base inicial para a futura gestao e digitalizacao de exames ocupacionais. Esta fase entrega apenas a fundacao do backend: API Spring Boot, health check, configuracao opcional de PostgreSQL e documentacao tecnica. Nenhuma regra de negocio, entidade, autenticacao completa ou frontend esta implementado ainda.

## Stack

- Java 21
- Spring Boot 4.1.1
- Maven Wrapper 3.9.16
- Spring Web MVC, Validation, Data JPA, Security e Flyway
- PostgreSQL 17 para desenvolvimento
- Docker Compose e GitHub Codespaces

## Requisitos

O GitHub Codespaces ja contem o ambiente recomendado. Fora dele, e preciso ter Docker para o PostgreSQL. O Maven Wrapper baixa a versao correta do Maven; para executar a aplicacao localmente tambem e necessario um JDK 21.

## Codespaces

1. Abra o repositorio no GitHub Codespaces.
2. Aguarde o comando de pos-criacao concluir.
3. Execute os comandos abaixo no terminal integrado.

A porta `8080` esta configurada para encaminhamento automatico.

## Executar sem banco

O perfil `local` e o padrao. Ele desabilita as auto-configuracoes de banco, permitindo validar a API isoladamente.

```bash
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

## Executar com PostgreSQL

Crie o arquivo de ambiente local a partir do modelo e ajuste somente valores locais quando necessario:

```bash
cp .env.example .env
docker compose up -d postgres
docker compose ps
```

Inicie a aplicacao com o profile `dev`, que ativa PostgreSQL e Flyway:

```bash
SPRING_PROFILES_ACTIVE=dev ./mvnw spring-boot:run
```

Para encerrar o banco:

```bash
docker compose down
```

O volume do PostgreSQL e preservado. Para remover tambem os dados locais, use `docker compose down -v` conscientemente.

## Estrutura

```text
src/main/java/br/com/occupational/exams
  auth/                    Preparacao para identidade e autorizacao
  company/                 Futuro dominio de empresas
  employee/                Futuro dominio de empregados
  technician/              Futuro dominio de tecnicos
  examination/             Dominio de exames e subtipos
  document/                Futuros documentos gerados
  audit/                   Futura trilha de auditoria
  shared/                  Contratos e componentes transversais
  health/                  Health check da fase atual
docs/                      Arquitetura, seguranca e plano do produto
```

## Configuracao de ambiente

As variaveis disponiveis estao em `.env.example`. Nunca versione `.env` nem credenciais reais. O profile `dev` usa `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USERNAME` e `DB_PASSWORD`; `SERVER_PORT` pode alterar a porta HTTP.

## Qualidade

```bash
./mvnw test
./mvnw verify
```

O compilador esta configurado para Java 21 e exibe warnings relevantes. Os testes incluem carregamento do contexto e o contrato HTTP de `/api/health`.

## Proximos passos

Consulte o [roadmap](docs/roadmap.md) e os documentos em `docs/` antes de iniciar a proxima etapa. O primeiro incremento de produto sera a revisao do modelo de dominio e das migrations, nao a criacao automatica de CRUDs.
