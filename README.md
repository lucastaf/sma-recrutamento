# SMA Recrutamento

Sistema multiagente (JADE) de triagem de currículos: extração do PDF, análise (score textual + LLM + embeddings),
agendamento automático da entrevista e e-mail ao candidato. Especificação em [docs.md](docs.md), tarefas em [tasks.md](tasks.md).

- `api/`: Spring Boot 3 + JADE 4.6.2 + PostgreSQL (JPA/Flyway) + MinIO + LangChain4j (Ollama).
- `web/`: React + TypeScript + Vite (pnpm, Biome). Telas: Vagas e Agenda.
- **Sem chave de API paga**: a LLM e os embeddings rodam localmente no Ollama (`qwen2.5:3b`, `nomic-embed-text`).

## Subir tudo com Docker

```bash
docker compose --profile app up --build
```

A primeira execução baixa os modelos do Ollama (alguns GB). Depois:

| Serviço | URL |
|---|---|
| Web | http://localhost:5173 |
| API | http://localhost:8080 |
| Caixa de e-mail (Mailpit) | http://localhost:8025 |
| Console do MinIO | http://localhost:9001 (admin / admin123) |

## Desenvolvimento (só a infraestrutura no Docker)

```bash
docker compose up -d
cd api && cp .env.example .env && mvn spring-boot:run
```

```bash
cd web && pnpm install && pnpm dev
```

Requisitos: Java 17+, Maven, Node 22+ e pnpm. Os currículos de teste em PDF estão em `api/exemplos/curriculos/`.

## Testes

```bash
cd api && mvn test                      # unitários
cd api && mvn test -Dtest=SchedulingServiceIT   # concorrência no agendamento (Testcontainers, precisa de Docker)
```

## Variáveis de ambiente

Veja [api/.env.example](api/.env.example): banco, MinIO, SMTP, `OLLAMA_BASE_URL`, `LLM_MODEL`, `EMBEDDING_MODEL`,
`LLM_TIMEOUT_SECONDS`, `MAIL_FROM`, `JADE_GUI`. O arquivo `.env` real nunca é versionado.

## Fluxo

`POST /openings/{id}/candidates` → grava no PostgreSQL e no MinIO → **ResumeExtractionAgent** (PDFBox) →
**ResumeAnalysisAgent** (3 scores, média) → se `final > minScore`: **InterviewSchedulingAgent** (primeiro slot livre,
limite por vaga, atômico) → **CandidateCommunicationAgent** (e-mail). Se o Ollama estiver fora do ar, a candidatura
continua `EM_ANDAMENTO` e é retomada no próximo start da API.
