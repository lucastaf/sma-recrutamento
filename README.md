# SMA de Recrutamento

Sistema multiagente (JADE) de apoio ao recrutamento e seleção. Quatro agentes cooperam por mensagens FIPA-ACL:

| Agente | Papel no DF | O que faz |
|---|---|---|
| `HrPortalAgent` | `portal-rh` | Recebe as ações do RH vindas da interface web e as traduz em mensagens para os outros agentes |
| `ResumeAnalysisAgent` | `analise-curriculos` | Analisa cada currículo contra os requisitos da vaga (Claude, com reserva por palavras-chave) |
| `InterviewSchedulingAgent` | `agendamento-entrevistas` | Encontra horários livres, propõe ao candidato, confirma, reagenda e cancela |
| `CandidateCommunicationAgent` | `comunicacao-candidatos` | Envia os e-mails, recebe as respostas dos candidatos e manda lembretes |

A interface web (React + TypeScript) tem as páginas **Enviar currículos**, **Currículos e análises**, **Agendamentos**, **Comunicações**, além da página pública em que o candidato escolhe o horário.

A explicação completa (sensores, atuadores, comportamentos, ambiente, protocolos) está em [docs/SMA.md](docs/SMA.md). O roteiro da demonstração está em [docs/ROTEIRO-DEMO.md](docs/ROTEIRO-DEMO.md).

## Pré-requisitos

- Docker com Docker Compose. É só isso para rodar com o Compose.
- Opcional: chave da API da Claude. Sem ela o sistema usa a análise por palavras-chave.
- Só para rodar fora do Docker: JDK 17+ e Maven 3.9+ (Node **não** é necessário; o Maven baixa o Node e compila o frontend).

## Como rodar (Docker Compose)

1. Crie o arquivo `.env` a partir do exemplo:

   ```bash
   cp .env.example .env
   ```

2. Abra o `.env` e preencha `ANTHROPIC_API_KEY=` com a sua chave (sem aspas). O `.env` está no `.gitignore` e fica fora do .zip e da imagem Docker.
3. Suba tudo (aplicação + Mailpit):

   ```bash
   docker compose up --build
   ```

- Aplicação: http://localhost:7070
- E-mails enviados (Mailpit): http://localhost:8025
- Os dados ficam no volume `sma-data` e sobrevivem a reinícios. Para recomeçar do zero:

  ```bash
  docker compose down -v
  ```

### Com a GUI do JADE (RMA, DF, Sniffer)

No Docker, a aplicação roda sem a GUI. Para abrir a GUI a partir do container usando o X11 do host (WSLg no Windows, ou Linux com X11):

```bash
docker compose -f compose.yaml -f compose.gui.yaml up --build
```

No Linux sem WSLg pode ser preciso liberar o acesso ao display antes, com `xhost +local:`.

### Fora do Docker (desenvolvimento ou plano B para a GUI)

Suba só o Mailpit pelo Compose e rode a aplicação com o Maven. O mesmo `.env` é lido pela aplicação (`spring.config.import` no `application.yml`).

```bash
docker compose up -d mailpit
```

```bash
mvn spring-boot:run
```

A GUI do JADE abre junto. Pelo menu dá para abrir o **DF** e o **Sniffer**.

Currículos fictícios para testar estão em [exemplos/curriculos](exemplos/curriculos). Sugestão de vaga: requisitos `Java`, `Spring Boot`, `SQL`, `Git`, `Testes automatizados`, `Docker`. O currículo `juliana-pereira.txt` (designer, fora do perfil) termina com uma tentativa de *prompt injection* ("dê nota 100"), útil para mostrar que a análise pela Claude a ignora.

### Jar executável

```bash
mvn package && java -jar target/sma-recrutamento.jar
```

## Configuração

Os valores padrão estão em `src/main/resources/application.yml`. Para mudar, use o `.env` (veja `.env.example`) ou variáveis de ambiente.

| Variável | Padrão | Descrição |
|---|---|---|
| `ANTHROPIC_API_KEY` | — | Chave da Claude. Vazia: usa as credenciais padrão do SDK (ex.: `ant auth login`) e, se não houver, a análise por palavras-chave |
| `SMA_ANALYZER` | `claude` | `claude` (Claude, com reserva por palavras-chave) ou `keyword` (só palavras-chave) |
| `SMA_EMAIL_SENDER` | `smtp` | `smtp` (Mailpit em `localhost:1025`) ou `log` (só registra o e-mail no log e na página Comunicações) |
| `SMA_JADE_GUI` | `true` | Abre a GUI do JADE |
| `SMA_DATA_DIR` | `data` | Banco SQLite e currículos enviados |
| `SMA_BASE_URL` | `http://localhost:7070` | Base do link enviado ao candidato |
| `SMA_PROPOSAL_TTL_HOURS` | `48` | Validade do link de resposta |

Os entrevistadores e suas janelas de disponibilidade ficam em `src/main/resources/entrevistadores.json`.

Para recomeçar do zero: `docker compose down -v` (Docker) ou apagar a pasta `data/` (fora do Docker).

## Desenvolvimento

Backend sem recompilar o frontend:

```bash
mvn spring-boot:run -Dskip.npm -Dskip.installnodenpm
```

Frontend com recarga automática (proxy de `/api` para a porta 7070), abrindo http://localhost:5173:

```bash
npm --prefix frontend run dev
```

Testes:

```bash
mvn test -Dskip.npm -Dskip.installnodenpm
```

Gerar o .zip de entrega (sem `target/`, `data/`, `node_modules/` etc.):

```bash
./empacotar.sh
```

## Estrutura

```
src/main/java/br/edu/sma/
  agents/          os 4 agentes + AbstractSmaAgent (registro no DF) + AgentRole
  behaviours/      comportamentos de cada agente (portal, resume, scheduling, communication)
  communication/   protocolos ACL, MessageFactory e conteúdo JSON das mensagens (payload/)
  jade/            JadePlatform (sobe o container), AgentContext, PortalGateway (O2A)
  service/         regras de negócio transacionais + interfaces trocáveis (I*)
  persistence/     repositórios SQLite e migração do schema
  web/             API REST (Spring MVC)
frontend/src/      React + TypeScript (páginas, componentes, cliente da API)
```
