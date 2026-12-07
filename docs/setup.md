# Guia de setup

Este guia leva o projeto do zero até o fluxo completo rodando: vagas, envio de currículo, análise
pelos agentes, entrevista na agenda e email na caixa de entrada.

## 1. Pré-requisitos

| Ferramenta | Versão | Para quê |
| --- | --- | --- |
| Docker + Compose v2 | recente | PostgreSQL, MinIO, Mailpit e (opcional) a aplicação inteira |
| Chave da API da Anthropic | — | score do LLM na análise |
| Java (JDK) | 17 ou mais novo | rodar a API fora do Docker |
| Node.js + pnpm | Node 22+, pnpm 10+ | rodar a web fora do Docker |

Maven não precisa ser instalado: o projeto traz o Maven Wrapper (`api/mvnw`).

Para obter a chave da Anthropic, crie uma em https://platform.claude.com (Settings → API keys).

## 2. Configuração

Todas as configurações ficam em um único `.env` na raiz do repositório, lido pelo Docker Compose e
pela API quando roda localmente. O arquivo não é versionado.

```bash
cp .env.example .env
```

Preencha pelo menos:

```dotenv
ANTHROPIC_API_KEY=sk-ant-...
```

| Variável | Padrão | Descrição |
| --- | --- | --- |
| `ANTHROPIC_API_KEY` | vazio | Chave da Anthropic. Sem ela, a análise falha de forma explícita (a candidatura termina como "Falha na análise") |
| `ANTHROPIC_MODEL` | `claude-haiku-5-5` | Modelo usado no score LLM |
| `DATABASE_URL`, `DATABASE_USERNAME`, `DATABASE_PASSWORD` | PostgreSQL local | Conexão JDBC |
| `MINIO_ENDPOINT`, `MINIO_ACCESS_KEY`, `MINIO_SECRET_KEY`, `MINIO_BUCKET` | MinIO local, bucket `curriculos` | Armazenamento dos PDFs (o bucket é criado sozinho) |
| `SMTP_HOST`, `SMTP_PORT`, `SMTP_USERNAME`, `SMTP_PASSWORD`, `SMTP_AUTH`, `SMTP_STARTTLS` | Mailpit (`localhost:1025`) | Envio de emails |
| `MAIL_FROM` | `SMA Recrutamento <recrutamento@sma.local>` | Remetente |
| `SEED_DEMO_DATA` | `true` | Com o banco vazio, cria vagas e candidaturas de exemplo |
| `CORS_ALLOWED_ORIGINS` | `http://localhost:5173,http://localhost:3000` | Origens liberadas para a web |
| `JADE_ENABLED` | `true` | Desligue só para depurar a API sem agentes |

Os embeddings não precisam de configuração: o modelo all-MiniLM-L6-v2 (~25 MB) roda dentro da JVM.

### Usando um SMTP real

Por padrão os emails vão para o Mailpit, que os captura em http://localhost:8025 sem enviar nada de
verdade. Para usar um servidor real (por exemplo, Gmail com senha de app):

```dotenv
SMTP_HOST=smtp.gmail.com
SMTP_HOST_DOCKER=smtp.gmail.com
SMTP_PORT=587
SMTP_USERNAME=voce@gmail.com
SMTP_PASSWORD=senha-de-app
SMTP_AUTH=true
SMTP_STARTTLS=true
MAIL_FROM=Seu Nome <voce@gmail.com>
```

`SMTP_HOST_DOCKER` é o host usado pela API dentro do Compose, onde o padrão é o serviço `mailpit`.

## 3. Rodar tudo com Docker

```bash
docker compose up -d --build
```

A primeira build baixa as dependências Maven e npm e leva alguns minutos. Depois:

- Web: http://localhost:3000
- API: http://localhost:8080/api/health
- Emails: http://localhost:8025
- MinIO: http://localhost:9001 (usuário `admin`, senha `admin123`)

Para acompanhar os agentes:

```bash
docker compose logs -f api
```

## 4. Rodar em modo de desenvolvimento

Suba só a infraestrutura:

```bash
docker compose up -d postgres minio mailpit
```

API (porta 8080; aplica as migrações Flyway e sobe o container JADE):

```bash
cd api && ./mvnw spring-boot:run
```

Web (porta 5173, com proxy de `/api` para a 8080):

```bash
cd web && pnpm install && pnpm dev
```

## 5. Testes e verificação

```bash
cd api && ./mvnw test
```

```bash
cd web && pnpm build && pnpm lint
```

Roteiro manual rápido:

1. Abra a web e entre em uma vaga aberta.
2. Envie um currículo de `api/src/main/resources/seed/curriculos/` (por exemplo `ana-souza.pdf`).
3. Acompanhe na lista: ela se atualiza sozinha e mostra qual agente está trabalhando (Lupa, Nota, Hora ou Eco) até a candidatura ficar "Concluído".
4. Abra o detalhe: texto extraído, três scores, score final e a entrevista, se marcada.
5. Veja a entrevista na Agenda e o email no Mailpit.

Para gerar novamente os PDFs de exemplo:

```bash
python3 scripts/generate_resumes.py
```

## 6. Dados de demonstração

Com `SEED_DEMO_DATA=true` e o banco vazio, a API cria na inicialização:

| Vaga | Situação | Candidaturas |
| --- | --- | --- |
| Desenvolvedor(a) Back-end Java Sênior | aberta, mínimo 60, até 3 entrevistas | Ana Souza (forte), Diego Martins (júnior), Bruno Lima (front-end) |
| Desenvolvedor(a) Front-end React | aberta, mínimo 65, até 2 | Fernanda Alves, Bruno Lima |
| Analista de Dados Pleno | aberta, mínimo 55, até 2 | Carla Mendes, Helena Rocha (PDF escaneado, sem texto) |
| Engenheiro(a) DevOps | aberta, mínimo 60, **1 entrevista** | Eduardo Costa, Gabriela Nunes, Rafael Pereira |
| Product Designer (UX/UI) | **fechada** | — |

Os currículos passam pelo fluxo real dos agentes, então os scores vêm de fato do LLM e dos
embeddings. Isso mostra todos os desfechos: entrevista marcada, não avançou, falha na leitura do PDF
e limite de entrevistas atingido.

Para recomeçar do zero (apaga banco e PDFs):

```bash
docker compose down -v
```

## 7. Problemas comuns

| Sintoma | Causa provável e solução |
| --- | --- |
| Candidaturas terminam em "Falha na análise" | `ANTHROPIC_API_KEY` ausente ou inválida. Corrija o `.env` e reinicie a API. Os logs mostram o motivo |
| `Connection refused` para o PostgreSQL ou MinIO | A infraestrutura não está de pé: `docker compose up -d postgres minio mailpit` |
| Porta 5432, 8080, 9000 ou 1025 ocupada | Pare o serviço local que usa a porta ou altere o mapeamento no `docker-compose.yml` |
| Porta 1099 ocupada | É a porta do JADE. Defina `JADE_PORT` com outro valor |
| O seed não roda | Ele só roda com o banco vazio. Use `docker compose down -v` para limpar |
| A candidatura fica "Em andamento" | A tela consulta a API a cada 1,5 s enquanto há processamento. Se não sair do lugar, veja `docker compose logs api` |
