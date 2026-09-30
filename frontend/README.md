# Frontend Toxicologico

Aplicação web em React, TypeScript e Vite para gestão ocupacional. A tela de empregados usa dados de demonstração no navegador; não há autenticação nem integração de cadastro com o backend.

## Requisitos

- Node.js 18 ou superior
- npm

## Instalação e execução

```bash
npm install
npm run dev
```

O Vite informa o endereço local, normalmente `http://localhost:5173`. A rota principal é `/empregados`; `/` redireciona para ela. Para validar o estado sem empregados, acesse `/empregados?empty=1`.

## Build e produção

```bash
npm run build
npm run preview
```

O build de produção é gerado em `dist/`. Para servir o SPA em um serviço Railway separado, o comando `npm start` publica essa pasta e encaminha rotas desconhecidas ao `index.html`, incluindo acessos diretos a `/empregados`. Configure o Root Directory como `/frontend`, o build command como `npm run build` e o start command como `npm start`.

## Variáveis de ambiente

Copie `.env.example` para `.env` em desenvolvimento e ajuste `VITE_API_URL` se necessário. Exemplo para produção:

```env
VITE_API_URL=https://toxicologico-production.up.railway.app
```

O valor é público no bundle do navegador e, nesta fase, ainda não é usado pela tela de empregados. Não coloque segredos nessa variável.

## Estrutura

- `src/components/`: componentes de interface, incluindo o formulário de empregado.
- `src/pages/`: reservado para futuras páginas.
- `src/services/`: configuração da URL da API e serviço mock de empregados.
- `src/types/`: tipos compartilhados do domínio no frontend.
- `src/layouts/`, `src/routes/`, `src/hooks/`, `src/assets/`: pontos de extensão para as próximas fases.
- `src/styles/`: estilos globais e responsivos.

Os registros de demonstração vivem em memória e são reiniciados ao recarregar a página. Os empregados de exemplo são identificados como demonstração e usam as empresas e áreas centralizadas em `src/data/companies.ts`. Técnicos e empregados de exemplo ficam em `src/data/technicians.ts` e `src/data/employees.ts`; seus tipos estão em `src/types/`. O serviço em `src/services/employees.ts` mantém as operações de listagem, criação, edição e alteração de situação para futura substituição por chamadas REST.