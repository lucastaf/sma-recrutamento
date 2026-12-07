# Frontend web (Recruta SMA)

Frontend do SMA de Recrutamento em React 19, TypeScript e Vite. Telas principais: **Vagas** (com candidaturas e detalhe de cada candidato) e **Agenda**.

Stack: Tailwind CSS v4, shadcn/ui sobre Base UI, TanStack Router (rotas por arquivo em `src/routes`), TanStack Query, React Hook Form + zod, sonner e motion.

## Requisitos

- Node.js 22+ com pnpm (versão fixada em `packageManager`; `corepack enable` instala a certa).
- Bun também executa os scripts (`bun run ...`).
- API Spring Boot rodando em `http://localhost:8080` para ver dados reais.

## Comandos

```bash
pnpm install   # dependências
pnpm dev       # servidor de desenvolvimento em http://localhost:5173
pnpm build     # checagem de tipos (tsc -b) + build de produção em dist/
pnpm lint      # Biome (lint + formatação)
pnpm format    # formata com Biome
pnpm preview   # serve o build localmente
```

## API e proxy

O cliente chama sempre caminhos relativos `/api/...`. Em desenvolvimento, o Vite encaminha `/api` para `http://localhost:8080` mantendo o prefixo. Para apontar outra API:

```bash
API_URL=http://192.168.0.10:8080 pnpm dev
```

As respostas são validadas com zod (`src/lib/api-types.ts`, espelho de `api/openapi.yaml`). Erros seguem RFC 9457: o `detail` aparece em toast e o mapa `errors` é aplicado aos campos do formulário.

O frontend não faz polling: os dados carregam ao abrir a página e depois das ações do próprio usuário. Candidaturas em andamento mostram um botão "Recarregar".

## Docker

```bash
docker build -t sma-web .
docker run -p 8081:80 --network <rede-da-api> sma-web
```

O `nginx.conf` serve o `dist/` com fallback de SPA para `index.html` e encaminha `/api/` para `http://api:8080` (nome do serviço da API na mesma rede), com limite de upload de 3 MB.

## Organização

- `src/routes/`: rotas (`/vagas`, `/vagas/$openingId`, `/vagas/$openingId/candidatos/$candidateId`, `/agenda`). `routeTree.gen.ts` é gerado pelo plugin do router.
- `src/features/{openings,candidates,interviews}/`: consultas (TanStack Query) e componentes de cada área.
- `src/lib/`: cliente da API, schemas zod, formatadores pt-BR em GMT-3 e rótulos.
- `src/components/`: layout, barra superior, tema, badges de status e barra de score. `src/components/ui/` contém os componentes do shadcn.
