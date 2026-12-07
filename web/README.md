# Frontend web

Frontend separado em React, TypeScript e Vite.

## Requisitos

- Node.js para uso com pnpm.
- pnpm como gerenciador de dependências e fonte do `pnpm-lock.yaml`.
- Bun também pode executar os scripts do projeto (`bun run ...`).

## Comandos

Instalar dependências:

```bash
pnpm install
```

Iniciar o servidor de desenvolvimento:

```bash
pnpm dev
# ou
bun run dev
```

Verificar tipos e gerar build:

```bash
pnpm build
# ou
bun run build
```

Verificar código com Biome:

```bash
pnpm lint
# ou
bun run lint
```

Formatar código:

```bash
pnpm format
# ou
bun run format
```
