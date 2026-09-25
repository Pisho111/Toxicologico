# Requisitos Iniciais

## Monorepo

A estrutura do projeto e organizada em monorepo:

- `backend/` para a API e servicos de dominio
- `frontend/` para a interface futura
- `docs/` para referencia tecnica e de requisitos

A separacao evita que a evolucao do backend e do frontend se misturem durante as etapas de desenvolvimento.

Este documento registra requisitos conhecidos, nao uma especificacao final de negocio, medicina ocupacional, legislacao trabalhista ou LGPD.

## Capacidades futuras

| Area | Necessidades conhecidas |
| --- | --- |
| Empresas | Cadastrar, editar, ativar e inativar empresas. |
| Empregados | Cadastrar, editar, consultar, pesquisar e inativar, preservando historico de exames. |
| Tecnicos | Cadastrar nome e COREN, vincular usuario e ativar ou inativar. |
| Autenticacao | Login, logout, sessao, perfis e controle de acesso. |
| Exames | Criar rascunhos, finalizar, consultar historico, registrar responsavel, data, hora e motivo, alem de gerar e imprimir documentos. |
| Tipos iniciais | Bafometro e toxicologico por urina. |
| Tipos futuros | Espirometria e outros tipos de exame. |
| Documentos | Termo de anuencia, formulario do exame, versao de template, impressao A4 e futura geracao de PDF. |
| Auditoria | Login, criacao, alteracao, finalizacao, cancelamento, geracao de documento e demais operacoes criticas. |

## Restricoes iniciais

- Registros com historico nao devem sofrer exclusao fisica indiscriminada; inativacao ou soft delete sera avaliado por dominio.
- Exames finalizados devem ser rastreaveis.
- Validacoes de entrada devem existir no backend, alem de qualquer validacao futura no frontend.
- Regras clinicas, trabalhistas e de aptidao dependem de definicao especializada antes de serem codificadas.
