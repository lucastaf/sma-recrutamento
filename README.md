# SMA de Recrutamento

Sistema multiagente (SMA) que automatiza a triagem de candidaturas por vaga. O recrutador cadastra a
vaga com requisitos e pesos; o candidato envia um PDF; quatro agentes **JADE** cuidam do resto:

| Agente | Faz |
| --- | --- |
| `extraction` | Lê o PDF do MinIO e extrai o texto com Apache PDFBox |
| `analysis` | Calcula três scores (busca textual ponderada, LLM da Anthropic, similaridade de embeddings) e decide se a candidatura avança |
| `scheduling` | Marca a entrevista no primeiro horário livre (seg–sex, GMT-3) respeitando o limite da vaga |
| `communication` | Envia os emails do processo, registra os envios e conclui a candidatura |

O frontend tem duas telas: **Vagas** (com as candidaturas e seus detalhes) e **Agenda**.

```
React + Vite  ──HTTP──▶  Spring Boot API  ──O2A──▶  Container JADE (4 agentes, FIPA-ACL)
                              │                          │
                              ├── PostgreSQL (estado)  ◀─┤
                              ├── MinIO (PDFs)         ◀─┤
                              └── SMTP / Mailpit       ◀─┘  + API da Anthropic (LLM)
```

Documentação:

- [Guia de setup](docs/setup.md): como rodar com Docker ou localmente, variáveis e problemas comuns.
- [Arquitetura do SMA](docs/arquitetura-sma.md): agentes, comunicação, ambiente e classificações.
- [Identidade visual](docs/branding.md): nome, cores e tipografia para apresentações.
- [Regras de negócio](docs.md) e [contrato da API](api/openapi.yaml).
- [Tarefas](tasks.md).

## Início rápido (Docker)

Pré-requisitos: Docker com Compose v2 e uma chave da API da Anthropic.

```bash
cp .env.example .env
```

Edite `.env` e preencha `ANTHROPIC_API_KEY`. Depois:

```bash
docker compose up -d --build
```

| Serviço | Endereço |
| --- | --- |
| Aplicação web | http://localhost:3000 |
| API | http://localhost:8080/api/health |
| Caixa de emails (Mailpit) | http://localhost:8025 |
| Console do MinIO | http://localhost:9001 (admin / admin123) |

Na primeira subida, com o banco vazio, o **seed de demonstração** cria 5 vagas reais e envia 10
currículos de exemplo pelo fluxo dos agentes. Em um ou dois minutos as candidaturas aparecem
analisadas, as entrevistas na Agenda e os emails no Mailpit. Desligue com `SEED_DEMO_DATA=false`.

## Desenvolvimento local

```bash
docker compose up -d postgres minio mailpit
```

```bash
cd api && ./mvnw spring-boot:run
```

```bash
cd web && pnpm install && pnpm dev
```

A web abre em http://localhost:5173 e encaminha `/api` para a API na porta 8080. Detalhes, testes e
solução de problemas no [guia de setup](docs/setup.md).

## Stack

Java 17 · Spring Boot 3.5 · JADE 4.6 · PostgreSQL 18 + Flyway · MinIO · Apache PDFBox ·
LangChain4j (Anthropic Claude + all-MiniLM-L6-v2 local) · Spring Mail · React 19 · Vite ·
TypeScript · Tailwind CSS · shadcn/ui (Base UI) · TanStack Router/Query.
