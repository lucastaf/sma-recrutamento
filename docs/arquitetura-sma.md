# Arquitetura do SMA de Recrutamento e Seleção

Relatório de arquitetura do sistema multiagente (SMA) de recrutamento, escrito para a apresentação da disciplina. As afirmações abaixo descrevem o **código atual** (`api/src/main/java/br/edu/sma/`, migrações Flyway, `application.yml` e `docker-compose.yml`). Onde o código diverge de `docs.md`, o texto segue o código e indica a diferença (ver também a [seção 10](#10-divergências-entre-o-código-e-docsmd)).

---

## Sumário

1. [Visão geral](#1-visão-geral)
2. [Os agentes](#2-os-agentes)
3. [Comunicação](#3-comunicação)
4. [Ambiente e percepção](#4-ambiente-e-percepção)
5. [Classificações de SMA](#5-classificações-de-sma)
6. [Persistência e estados](#6-persistência-e-estados)
7. [Análise: os três scores](#7-análise-os-três-scores)
8. [Decisões de projeto e limitações](#8-decisões-de-projeto-e-limitações)
9. [Roteiro sugerido de apresentação](#9-roteiro-sugerido-de-apresentação)
10. [Alinhamento entre o código e docs.md](#10-alinhamento-entre-o-código-e-docsmd)

---

## 1. Visão geral

### 1.1 O problema

A triagem de currículos é repetitiva: ler cada PDF, comparar com os requisitos da vaga, decidir quem avança, achar um horário livre na agenda do entrevistador e avisar o candidato. O sistema automatiza esse fluxo **por vaga**. Depois que o recrutador cadastra a vaga e o candidato envia o currículo, nenhuma ação humana é necessária até a entrevista.

### 1.2 O que o sistema faz, de ponta a ponta

1. O recrutador cadastra uma vaga: título, descrição, requisitos com peso inteiro de 0 a 100, score mínimo, limite de entrevistas e status aberta/fechada.
2. Dentro de uma vaga aberta, envia nome, email e um PDF de até 2 MB.
3. A API valida o upload, cria a candidatura (`EM_ANDAMENTO`), salva o PDF no MinIO e, **após o commit**, entrega o id da candidatura ao agente de extração.
4. O **agente de extração** lê o PDF com PDFBox, grava o texto no PostgreSQL e avisa o agente de análise.
5. O **agente de análise** calcula três scores (textual, LLM e embeddings), grava o resultado e decide: se o score final for maior que o mínimo, pede uma entrevista ao agente de agendamento; senão, encerra o processo.
6. O **agente de agendamento** reserva o primeiro horário livre após o envio, respeitando o limite de entrevistas da vaga, ou recusa o pedido.
7. O **agente de comunicação** envia cada email ao candidato, registra o envio e, na etapa final, marca a candidatura como `CONCLUIDO`.
8. O frontend acompanha a candidatura sozinho: enquanto ela está em andamento, consulta a API a cada 1,5 s e mostra qual agente está trabalhando (campo `stage`, derivado do rastro que cada agente deixa no banco).

### 1.3 Stack tecnológica

| Camada | Tecnologia | Uso no sistema |
|---|---|---|
| Linguagem / build | Java 17, Maven | Backend inteiro |
| Framework | Spring Boot 3.5 (web, validation, data-jpa, mail) | API HTTP, injeção de dependências, transações |
| Plataforma de agentes | JADE 4.6.2 (`de.enflexit.jade`) | Container principal com 4 agentes, mensagens FIPA-ACL |
| Banco | PostgreSQL 18 + Flyway + Spring Data JPA/Hibernate | Estado compartilhado (vagas, candidaturas, análises, entrevistas, emails) |
| Armazenamento de objetos | MinIO (S3 compatível), cliente `io.minio` 8.5 | PDFs originais, chave `{id}_{nome-normalizado}` |
| Extração de texto | Apache PDFBox 3.0 | Extração determinística, sem LLM |
| LLM | LangChain4j 1.24 + Anthropic Claude (`ANTHROPIC_MODEL`) | Score semântico de 0 a 100 com justificativa |
| Embeddings | LangChain4j `all-MiniLM-L6-v2` (ONNX, dentro da JVM) | Similaridade de cosseno currículo × vaga |
| Email | Spring Boot Starter Mail (SMTP); Mailpit em desenvolvimento | Notificações ao candidato |
| Frontend | React + TypeScript + Vite, TanStack Router/Query, shadcn/ui | Telas Vagas e Agenda |
| Implantação | Docker Compose (postgres, minio, mailpit, api, web) | Ambiente completo com um comando |

### 1.4 Diagrama de componentes e implantação

```mermaid
flowchart LR
    user(["Recrutador"])
    cand(["Candidato"])

    subgraph WEB["Frontend React + Vite :3000"]
        vagas["Tela Vagas"]
        agenda["Tela Agenda"]
    end

    subgraph API["Spring Boot API :8080"]
        ctrl["Controllers REST"]
        svc["Serviços de domínio"]
        bridge["JadePlatform - ponte O2A"]
        subgraph JADE["Container principal JADE"]
            ext["extraction<br/>ResumeExtractionAgent"]
            ana["analysis<br/>ResumeAnalysisAgent"]
            sch["scheduling<br/>InterviewSchedulingAgent"]
            com["communication<br/>CandidateCommunicationAgent"]
        end
        onnx["all-MiniLM-L6-v2<br/>embeddings na JVM"]
    end

    pg[("PostgreSQL<br/>estado compartilhado")]
    minio[("MinIO<br/>bucket curriculos")]
    claude["Anthropic API<br/>Claude"]
    smtp["SMTP / Mailpit :8025"]

    user --> vagas
    user --> agenda
    vagas -->|"HTTP JSON e multipart"| ctrl
    agenda -->|"HTTP JSON"| ctrl
    ctrl --> svc
    svc -->|"PDF original"| minio
    svc -->|"JPA"| pg
    svc -->|"evento após commit"| bridge
    bridge -->|"putO2AObject"| ext
    ext -->|"ACL INFORM"| ana
    ana -->|"ACL REQUEST"| sch
    sch -->|"ACL INFORM ou REFUSE"| ana
    ext -->|"ACL INFORM"| com
    ana -->|"ACL INFORM"| com
    sch -->|"ACL INFORM"| com
    ext -.->|"lê PDF"| minio
    ext -.->|"grava texto"| pg
    ana -.->|"grava scores"| pg
    ana -.-> claude
    ana -.-> onnx
    sch -.->|"SELECT FOR UPDATE"| pg
    com -.->|"registra email"| pg
    com -.-> smtp
    smtp -.-> cand
```

Linhas cheias são chamadas e mensagens; linhas tracejadas são acessos dos agentes ao ambiente (via serviços Spring).

### 1.5 Contrato HTTP (resumo de `api/openapi.yaml`)

| Método e rota | Função |
|---|---|
| `GET /api/health` | Verifica se a API está ativa |
| `GET/POST /api/openings` | Lista e cadastra vagas |
| `GET/PUT/DELETE /api/openings/{id}` | Detalha, substitui ou exclui (só sem candidaturas) |
| `PATCH /api/openings/{id}/status` | Abre ou fecha a vaga |
| `GET/POST /api/openings/{id}/candidates` | Lista candidaturas e **envia currículo (dispara os agentes)** |
| `GET /api/candidates/{id}` | Detalhe: texto extraído, scores, entrevista, emails, `status` e `outcome` |
| `GET /api/candidates/{id}/resume` | Baixa o PDF original do MinIO |
| `GET /api/interviews` | Agenda em ordem cronológica |
| `PATCH /api/interviews/{id}` | Marca entrevista como realizada ou não realizada |

O frontend nunca fala com os agentes. O único ponto de entrada do SMA é o `POST` de candidatura.

---

## 2. Os agentes

Na interface e na apresentação, cada agente tem um personagem: uma forma de cor sólida com dois olhos.
Os olhos mostram o estado do agente em cada candidatura (atento, concluiu, falhou ou aguardando). A tela de
detalhe e a lista de candidaturas mostram, em tempo real, qual personagem está trabalhando.

![Os quatro agentes: Lupa (extração), Nota (análise), Hora (agendamento) e Eco (comunicação)](brand/agentes/agentes.svg)

| Personagem | Agente JADE | Forma e por quê |
|---|---|---|
| <img src="brand/agentes/lupa.svg" width="56" alt="Lupa"> **Lupa** | `extraction` (`ResumeExtractionAgent`) | Círculo azul, como uma lente que lê o PDF |
| <img src="brand/agentes/nota.svg" width="56" alt="Nota"> **Nota** | `analysis` (`ResumeAnalysisAgent`) | Triângulo âmbar, a cor da decisão (score final > mínimo) |
| <img src="brand/agentes/hora.svg" width="56" alt="Hora"> **Hora** | `scheduling` (`InterviewSchedulingAgent`) | Quadrado verde-água inclinado, como uma folha de calendário |
| <img src="brand/agentes/eco.svg" width="56" alt="Eco"> **Eco** | `communication` (`CandidateCommunicationAgent`) | Nuvem roxa, como um balão de fala |

![Estados dos personagens: atento ou trabalhando, concluiu, falhou e aguardando](brand/agentes/estados.svg)

### 2.1 Infraestrutura comum

- **Inicialização** (`agents/JadePlatform.java`): no `ApplicationReadyEvent` do Spring, cria o *main container* JADE (`Profile.MAIN=true`, `GUI=false`, porta `1099`, `NO_MTP=true`, ou seja, sem transporte HTTP externo, pois todos os agentes estão no mesmo container). Cria os quatro agentes com nomes locais fixos (`AgentNames`: `extraction`, `analysis`, `scheduling`, `communication`). No `ContextClosedEvent`, mata o container e desliga o runtime.
- **Injeção de dependências**: cada agente recebe **um serviço Spring como argumento de criação** (`createNewAgent(nome, classe, new Object[]{servico})`) e o recupera em `setup()` com `AgentArguments.require(this, Tipo.class)`. Assim o agente fica com a coordenação e o serviço com a regra de negócio e o acesso a dados.
- **Comportamento base** (`agents/messaging/MessageHandlerBehaviour.java`): um `CyclicBehaviour` que faz `receive(template)`. Sem mensagem, chama `block()` (o agente dorme até chegar algo, sem espera ativa). Com mensagem, chama `handle()` dentro de um `try/catch`, de modo que a falha em uma mensagem é registrada em log e não derruba o agente.
- **Concorrência**: cada agente JADE roda em sua própria thread, e os comportamentos de um mesmo agente são escalonados de forma cooperativa (um por vez). Os quatro agentes trabalham em paralelo entre si, mas cada um processa suas mensagens em série.

### 2.2 Lupa: agente de extração (`ResumeExtractionAgent`)

<img src="brand/agentes/lupa.svg" width="72" alt="Lupa">

**Responsabilidade:** transformar o PDF armazenado em texto persistido e iniciar a análise.

| Item | Detalhe |
|---|---|
| Comportamento | `ExtractResumeBehaviour` (`CyclicBehaviour`) que lê a fila **O2A** (`getO2AObject()`). O agente ativa o canal com `setEnabledO2ACommunication(true, 0)` (fila sem limite). |
| Percebe | Um `CandidateRef(candidateId)` colocado pela API após o commit; o registro da candidatura no PostgreSQL; os bytes do PDF no MinIO. |
| Age | `ResumeExtractionService.extractAndStore`: carrega o PDF do MinIO, extrai com `PDFTextStripper`, grava `curriculum_text`. Depois envia ACL. |
| Decide | Regra condição-ação: texto extraído e não vazio, então `INFORM` para `analysis`; qualquer exceção, então `INFORM` de notificação `EXTRACTION_FAILED` para `communication`. |
| Envia | `INFORM / resume-analysis` para `analysis`, ou `INFORM / candidate-notification` para `communication`. |
| Falhas | PDF inválido, protegido por senha, sem permissão de extração ou sem texto (imagem escaneada) lançam `ResumeExtractionException`. Falha ao ler o MinIO (`StorageException`) também cai no mesmo `catch`. Em todos os casos o processo é encerrado com email explícito e a análise não começa. |

**PEAS**

| P (desempenho) | E (ambiente) | A (atuadores) | S (sensores) |
|---|---|---|---|
| Texto extraído fiel e não vazio; nenhuma análise iniciada sem texto; latência baixa | Fila O2A, bucket MinIO, tabela `candidates` | Gravação de `curriculum_text`; envio de ACL para análise ou comunicação | `getO2AObject()`; leitura do PDF no MinIO; leitura da candidatura no banco |

### 2.3 Nota: agente de análise (`ResumeAnalysisAgent`)

<img src="brand/agentes/nota.svg" width="72" alt="Nota">

**Responsabilidade:** avaliar a aderência do currículo à vaga e decidir se o candidato segue para entrevista.

| Item | Detalhe |
|---|---|
| Comportamentos | `AnalyzeResumeBehaviour` (template: `conversationId=resume-analysis` e `INFORM`) e `ReceiveSchedulingReplyBehaviour` (template: `conversationId=interview-scheduling` e `INFORM` ou `REFUSE`). Ambos estendem `MessageHandlerBehaviour`. |
| Percebe | Mensagem com o id da candidatura; do banco, texto do currículo, vaga, requisitos e pesos, score mínimo. |
| Age | `AnalysisService.analyze`: lê os dados em uma transação curta, executa os três modelos **fora da transação** (para não segurar conexão durante a chamada ao LLM) e grava `candidate_analyses` em outra transação. |
| Decide | `CandidateAnalysis.isApproved()`: **score final estritamente maior que o mínimo** (`final > min`). O final é arredondado para 2 casas (`HALF_UP`) antes da comparação, e o mínimo usado fica gravado junto com a análise. |
| Envia | Aprovado: `INFORM` `INVITED` para `communication` e depois `REQUEST / interview-scheduling` para `scheduling`. Reprovado: `INFORM` `NOT_ADVANCED`. Falha: `INFORM` `ANALYSIS_FAILED`. |
| Recebe de volta | `INFORM` (entrevista criada) ou `REFUSE` (limite atingido) do agendamento; apenas registra em log, fechando o protocolo de pedido. |
| Falhas | Qualquer erro dos modelos (sem `ANTHROPIC_API_KEY`, resposta sem JSON, score fora de 0 a 100, timeout) vira `AnalysisException`; nada é persistido e o processo é encerrado com `ANALYSIS_FAILED`. |

**PEAS**

| P | E | A | S |
|---|---|---|---|
| Score que ordena bem os candidatos; decisão coerente com o mínimo da vaga; nenhum aprovado com scores inválidos | Tabelas `candidates`, `openings`, `openings_requirements`; API da Anthropic; modelo ONNX local | Gravação de `candidate_analyses`; `REQUEST` ao agendamento; pedidos de notificação | Mensagens ACL; leitura do texto e da vaga; respostas do LLM e do modelo de embeddings |

### 2.4 Hora: agente de agendamento (`InterviewSchedulingAgent`)

<img src="brand/agentes/hora.svg" width="72" alt="Hora">

**Responsabilidade:** reservar uma entrevista para candidatos aprovados, sem ultrapassar o limite da vaga nem sobrepor horários.

| Item | Detalhe |
|---|---|
| Comportamento | `ScheduleInterviewBehaviour` (template: `conversationId=interview-scheduling` e `REQUEST`). |
| Percebe | O pedido com o id da candidatura; do banco, `applied_at`, a vaga (com trava), a contagem de entrevistas da vaga e os horários já ocupados. |
| Age | `SchedulingService.schedule` (transacional) cria a linha em `interviews` com `done=false`. |
| Decide | (1) Se a candidatura já tem entrevista, devolve a mesma (idempotente). (2) Trava a vaga com `SELECT ... FOR UPDATE` (`@Lock(PESSIMISTIC_WRITE)` em `findByIdForUpdate`). (3) Se `count(entrevistas da vaga) >= max_interviews`, recusa. (4) Senão, `InterviewCalendar.firstFreeSlotAfter(applied_at, ocupados)`: primeiro início **estritamente posterior** ao envio, de segunda a sexta em GMT-3, entre `08:00, 09:00, 10:00, 11:00, 13:30, 14:30, 15:30, 16:30` (slots de 1 h dentro de 08:00–12:00 e 13:30–18:00), que não esteja ocupado, buscando até 366 dias à frente. |
| Envia | Resposta ao `REQUEST`: `INFORM` com `interviewId` e `scheduledAt`, ou `REFUSE`, ou `FAILURE`. Também `INFORM` para `communication`: `INTERVIEW_SCHEDULED` ou `INTERVIEW_LIMIT_REACHED`. |
| Falhas | Exceção (por exemplo, nenhum horário livre em um ano ou violação de unicidade) gera `FAILURE` para o solicitante; a análise então pede o email de falha técnica (`ANALYSIS_FAILED`), que conclui a candidatura (seção 8.3). |

**PEAS**

| P | E | A | S |
|---|---|---|---|
| Entrevista o mais cedo possível após o envio; nunca exceder o limite da vaga; nunca dois candidatos no mesmo horário | Tabelas `interviews`, `openings`, `candidates`; calendário comercial GMT-3 | Inserção em `interviews`; resposta `INFORM`/`REFUSE`/`FAILURE`; pedido de notificação | Mensagem `REQUEST`; consulta de contagem e de horários ocupados sob trava |

### 2.5 Eco: agente de comunicação (`CandidateCommunicationAgent`)

<img src="brand/agentes/eco.svg" width="72" alt="Eco">

**Responsabilidade:** falar com o candidato e encerrar o processo.

| Item | Detalhe |
|---|---|
| Comportamento | `NotifyCandidateBehaviour` (template: `conversationId=candidate-notification` e `INFORM`). |
| Percebe | `NotificationRequest(candidateId, type)` de qualquer outro agente; nome, email, vaga e eventual horário de entrevista no banco. |
| Age | `NotificationService.notify`: `NotificationComposer` monta o texto em português, `EmailSender` envia por SMTP, grava uma linha em `notifications` (com o erro técnico, se houver) e, se o tipo for terminal, chama `candidate.conclude()`. |
| Decide | Mapeamento direto: o tipo define o modelo de email e se o processo termina. Terminais: `EXTRACTION_FAILED`, `ANALYSIS_FAILED`, `NOT_ADVANCED`, `INTERVIEW_SCHEDULED`, `INTERVIEW_LIMIT_REACHED`. Não terminal: `INVITED`. |
| Envia | Não envia ACL; é o fim da cadeia. Atua no mundo externo (email). |
| Falhas | Falha de SMTP **não** impede a conclusão: o erro fica em `notifications.error` e o status muda para `CONCLUIDO` mesmo assim. |

**PEAS**

| P | E | A | S |
|---|---|---|---|
| Todo candidato recebe um email final; todo envio fica auditável; processo sempre concluído | Servidor SMTP, caixa do candidato, tabelas `notifications` e `candidates` | Envio de email; gravação do log; mudança de status para `CONCLUIDO` | Mensagens ACL `candidate-notification`; leitura da candidatura e da entrevista |

---

## 3. Comunicação

### 3.1 FIPA-ACL no JADE

Toda a coordenação entre agentes usa mensagens **FIPA-ACL** (`jade.lang.acl.ACLMessage`), criadas e lidas pela classe utilitária `AclMessages`:

- **Performativas usadas:** `INFORM` (comunicar um fato: texto pronto, entrevista criada, pedido de notificação), `REQUEST` (pedir uma ação: agendar), `REFUSE` (recusar o pedido: limite atingido), `FAILURE` (a ação foi tentada e falhou).
- **`conversationId`** (`Conversations`): `resume-analysis`, `interview-scheduling`, `candidate-notification`. Cada comportamento filtra a fila com `MessageTemplate.and(MatchConversationId, MatchPerformative)`, então um agente com dois comportamentos (análise) separa naturalmente as mensagens de cada protocolo.
- **Linguagem de conteúdo:** `language = "application/json"`; o conteúdo é JSON serializado com Jackson a partir de *records* (`Payloads`). Não há ontologia JADE (SL/Content Manager); o "vocabulário" é o conjunto de records.
- **Respostas:** `AclMessages.reply` usa `createReply()`, que mantém `conversationId`, `in-reply-to` e o destinatário (o remetente original).
- **Endereçamento:** por nome local fixo (`new AID("scheduling", AID.ISLOCALNAME)`), sem consulta ao DF (páginas amarelas).
- **Payloads só com ids:** `CandidateRef(candidateId)`, `NotificationRequest(candidateId, type)`, `SchedulingOutcome(candidateId, interviewId, scheduledAt)`. O estado vive no banco.

### 3.2 Canal O2A (object-to-agent)

A API não é um agente JADE, então não envia ACL. A ponte é o mecanismo **O2A**: `CandidateService.apply` publica `CandidateAppliedEvent`; `JadePlatform.onCandidateApplied` é um `@TransactionalEventListener` (fase padrão `AFTER_COMMIT`) que chama `extractionAgent.putO2AObject(new CandidateRef(id), AgentController.ASYNC)`. Como a entrega acontece só depois do commit, o agente sempre encontra a candidatura e a referência do PDF no banco. Se o upload ao MinIO falhar, a transação é desfeita e nenhum agente é acionado.

### 3.3 Protocolo de pedido entre análise e agendamento

É uma versão simplificada do **FIPA Request Interaction Protocol**: o iniciador (`analysis`) envia `REQUEST`; o participante (`scheduling`) responde `INFORM` (feito, com o resultado), `REFUSE` (não vai fazer, limite atingido) ou `FAILURE` (tentou e falhou). Diferenças em relação à especificação: não há `AGREE` intermediário, e o iniciador não bloqueia esperando a resposta (ela é tratada de forma assíncrona por outro comportamento cíclico). Os comportamentos prontos do JADE (`AchieveREInitiator`/`AchieveREResponder`) não foram usados.

### 3.4 Tabela de mensagens

| # | De → Para | Performativa | conversationId | Payload JSON | Quando |
|---|---|---|---|---|---|
| 0 | API → extraction | O2A (não é ACL) | n/a | `CandidateRef{candidateId}` | Após o commit da candidatura |
| 1 | extraction → analysis | INFORM | `resume-analysis` | `{"candidateId": 42}` | Texto extraído e gravado |
| 2 | extraction → communication | INFORM | `candidate-notification` | `{"candidateId": 42, "type": "EXTRACTION_FAILED"}` | PDF ilegível ou erro na extração |
| 3 | analysis → communication | INFORM | `candidate-notification` | `type: ANALYSIS_FAILED` | Falha em algum modelo |
| 4 | analysis → communication | INFORM | `candidate-notification` | `type: NOT_ADVANCED` | `final <= min` |
| 5 | analysis → communication | INFORM | `candidate-notification` | `type: INVITED` | `final > min` (antes do pedido) |
| 6 | analysis → scheduling | REQUEST | `interview-scheduling` | `{"candidateId": 42}` | `final > min` |
| 7 | scheduling → analysis | INFORM (reply) | `interview-scheduling` | `{"candidateId": 42, "interviewId": 7, "scheduledAt": "2026-12-08T09:00-03:00"}` | Entrevista criada |
| 8 | scheduling → analysis | REFUSE (reply) | `interview-scheduling` | `{"candidateId": 42, "interviewId": null, "scheduledAt": null}` | Limite da vaga atingido |
| 9 | scheduling → analysis | FAILURE (reply) | `interview-scheduling` | idem, com nulos | Exceção no agendamento; a análise responde pedindo `ANALYSIS_FAILED` à comunicação |
| 10 | scheduling → communication | INFORM | `candidate-notification` | `type: INTERVIEW_SCHEDULED` | Após o INFORM 7 |
| 11 | scheduling → communication | INFORM | `candidate-notification` | `type: INTERVIEW_LIMIT_REACHED` | Após o REFUSE 8 |

### 3.5 Caminho feliz: aprovado e agendado

```mermaid
sequenceDiagram
    autonumber
    actor R as Recrutador
    participant API as API Spring
    participant DB as PostgreSQL
    participant S3 as MinIO
    participant EX as extraction
    participant AN as analysis
    participant SC as scheduling
    participant CO as communication
    participant MAIL as SMTP

    R->>API: POST /openings/7/candidates com nome, email e PDF
    API->>DB: INSERT candidates status EM_ANDAMENTO
    API->>S3: putObject 42_ana-souza
    API-->>R: 202 Accepted
    Note over API,DB: commit da transação
    API-)EX: putO2AObject CandidateRef 42
    EX->>S3: getObject
    EX->>DB: UPDATE curriculum_text
    EX-)AN: INFORM resume-analysis candidateId=42
    AN->>DB: lê texto, vaga e requisitos
    AN->>AN: score textual e embeddings locais
    AN->>AN: score LLM via Anthropic
    AN->>DB: INSERT candidate_analyses
    Note over AN: final maior que min
    AN-)CO: INFORM candidate-notification INVITED
    AN-)SC: REQUEST interview-scheduling candidateId=42
    CO->>MAIL: email de convite
    CO->>DB: INSERT notifications
    SC->>DB: SELECT opening FOR UPDATE e COUNT interviews
    SC->>DB: INSERT interviews no primeiro slot livre
    SC-)AN: INFORM interviewId e scheduledAt
    SC-)CO: INFORM candidate-notification INTERVIEW_SCHEDULED
    CO->>MAIL: email com data e hora
    CO->>DB: INSERT notifications e status CONCLUIDO
```

### 3.6 Caminhos alternativos

```mermaid
sequenceDiagram
    participant EX as extraction
    participant AN as analysis
    participant SC as scheduling
    participant CO as communication
    participant DB as PostgreSQL

    alt Falha de extração - PDF protegido, inválido ou sem texto
        EX->>EX: PDFBox lança ResumeExtractionException
        EX-)CO: INFORM EXTRACTION_FAILED
        CO->>DB: registra email e status CONCLUIDO
        Note over AN,SC: análise e agendamento não são acionados
    else Não avançou - final menor ou igual ao mínimo
        EX-)AN: INFORM resume-analysis
        AN->>DB: grava candidate_analyses
        AN-)CO: INFORM NOT_ADVANCED
        CO->>DB: registra email e status CONCLUIDO
    else Falha na análise - LLM indisponível ou resposta inválida
        EX-)AN: INFORM resume-analysis
        AN->>AN: AnalysisException, nada é gravado
        AN-)CO: INFORM ANALYSIS_FAILED
        CO->>DB: registra email e status CONCLUIDO
    else Limite de entrevistas atingido
        EX-)AN: INFORM resume-analysis
        AN-)CO: INFORM INVITED
        AN-)SC: REQUEST interview-scheduling
        SC->>DB: SELECT FOR UPDATE, COUNT maior ou igual a max_interviews
        SC-)AN: REFUSE
        SC-)CO: INFORM INTERVIEW_LIMIT_REACHED
        CO->>DB: registra email e status CONCLUIDO
    end
```

Observação: no caso de limite atingido o candidato recebe dois emails, o convite (`INVITED`) e depois o aviso de que as entrevistas esgotaram, porque a análise anuncia a aprovação antes de saber a resposta do agendamento.

---

## 4. Ambiente e percepção

### 4.1 Como os agentes "veem" o mundo

- **Orientado a eventos, sem polling.** Nenhum agente consulta o banco periodicamente. Cada comportamento cíclico fica bloqueado (`block()`) até chegar uma mensagem ACL ou um objeto O2A. A percepção é **disparada por mensagem**.
- **A mensagem diz "o quê", o banco diz "como está".** As mensagens carregam só o id da candidatura. Ao receber, o agente lê do PostgreSQL o estado atual (texto, vaga, requisitos, entrevistas). O PostgreSQL funciona como o **estado do mundo compartilhado**; o MinIO guarda o artefato bruto (PDF).
- **Efetuadores.** Os agentes alteram o ambiente gravando no banco (texto, análise, entrevista, log de emails, status) e agindo no mundo externo (email via SMTP, chamada ao LLM).
- **Agentes sem estado interno relevante.** Nenhum campo de instância guarda dados de candidaturas; reiniciar a aplicação não perde conhecimento (perde apenas mensagens em trânsito, ver 8.3).

### 4.2 Propriedades do ambiente (Russell & Norvig)

| Propriedade | Classificação | Justificativa |
|---|---|---|
| Observabilidade | **Parcialmente observável** | Cada agente percebe apenas o que a mensagem indica e o que consulta no banco para aquela candidatura. Não vê o que os outros agentes estão fazendo, nem a qualidade "real" do candidato, nem a agenda real do entrevistador fora do sistema. Do ponto de vista dos dados persistidos, o estado relevante é acessível, o que torna o ambiente próximo de acessível para o agendamento. |
| Determinismo | **Estocástico** (no todo) | O score LLM é não determinístico: a mesma entrada pode gerar notas diferentes. Há também incertezas externas (SMTP fora do ar, timeout da API, MinIO indisponível). Extração (PDFBox), score textual, embeddings (modelo local fixo) e agendamento são determinísticos dado o estado. |
| Episódico ou sequencial | **Sequencial** | A análise de um currículo é praticamente episódica (não depende das anteriores), mas o agendamento é sequencial: cada entrevista ocupa um horário global e consome o limite da vaga, afetando as decisões seguintes. |
| Estático ou dinâmico | **Dinâmico** | Enquanto um agente decide, o mundo pode mudar: novas candidaturas chegam, o recrutador edita requisitos, fecha a vaga ou marca entrevistas como realizadas, e o tempo passa. O mínimo usado é gravado com a análise justamente porque a vaga pode mudar depois. |
| Discreto ou contínuo | **Discreto** | Estados e ações são finitos: status em dois valores, oito inícios de entrevista por dia útil, seis tipos de notificação. Os scores são reais em [0, 100], mas a decisão é um limiar binário. |
| Agente único ou multiagente | **Multiagente cooperativo** | Quatro agentes com papéis distintos e um objetivo comum (concluir cada candidatura corretamente); não há competição. |
| Conhecido ou desconhecido | **Conhecido** | As regras (pesos, limite, calendário) são explícitas e codificadas. |

---

## 5. Classificações de SMA

Referências usadas: Wooldridge, *An Introduction to MultiAgent Systems*; Russell & Norvig, *Artificial Intelligence: A Modern Approach*; especificações FIPA (ACL Message Structure, Communicative Act Library, Request Interaction Protocol).

### 5.1 Arquitetura de agente: reativo, deliberativo ou híbrido

| Agente | Classificação | Por quê (no código) |
|---|---|---|
| extraction | **Reativo** | Regra condição-ação sobre o resultado do PDFBox (`try` envia para análise, `catch` envia falha). Não há modelo simbólico nem planejamento. |
| analysis | **Híbrido** | A camada de controle é reativa (comportamento cíclico disparado por mensagem), mas a decisão usa um componente de raciocínio: o LLM avalia o currículo e devolve nota e justificativa, combinado com modelos numéricos. Não é BDI: não há crenças, desejos e intenções explícitos. |
| scheduling | **Deliberativo leve** | Mantém, a cada pedido, um modelo do calendário (horários ocupados, contagem da vaga) e faz uma busca ordenada pelo primeiro estado que satisfaz as restrições do objetivo. |
| communication | **Reativo** | Mapeia tipo de notificação para modelo de email; sem escolha entre alternativas. |
| **Sistema** | **Predominantemente reativo, com um agente híbrido** | A coordenação é toda por eventos; a parte "cognitiva" está concentrada na análise. |

### 5.2 Tipos de agente (Russell & Norvig)

| Agente | Tipo | Justificativa |
|---|---|---|
| extraction | Reflexo simples | Ação depende só da percepção atual (o PDF dessa candidatura). |
| analysis | Baseado em utilidade | Calcula uma medida de utilidade (score final 0–100, média de três avaliadores) e escolhe a ação pelo valor: `final > min`. A decisão em si é um limiar, mas é tomada sobre uma função de utilidade. |
| scheduling | Baseado em objetivos, com modelo | Objetivo: "candidato com entrevista válida". Usa um modelo do mundo (calendário comercial em GMT-3, slots ocupados globalmente, limite da vaga) e busca o primeiro estado que atinge o objetivo. Pode concluir que o objetivo é inatingível (`REFUSE`). |
| communication | Reflexo simples (com efeito de estado) | Tipo recebido → email; tipo terminal → `CONCLUIDO`. |

### 5.3 Propriedades de Wooldridge & Jennings

| Propriedade | Grau | Evidência e ressalvas |
|---|---|---|
| Autonomia | Média | Cada agente tem thread própria e decide sozinho dentro do seu papel (o agendamento pode recusar um pedido; a análise decide quem avança). Depois do evento O2A, nenhum componente externo controla o fluxo. Por outro lado, os agentes não escolhem seus objetivos. |
| Reatividade | Alta | Toda a atividade é resposta a eventos (O2A e ACL), com `block()` até a próxima percepção. |
| Proatividade | Baixa | Nenhum agente age sem estímulo: não há comportamentos periódicos (`TickerBehaviour`) nem retomada de processos parados. A iniciativa mais clara é a análise, que, ao aprovar, delega o objetivo "entrevistar" ao agendamento. |
| Habilidade social | Média | Comunicação em FIPA-ACL com performativas, `conversationId` e um protocolo de pedido/resposta com recusa. Não há negociação (por exemplo, Contract Net), ontologia formal nem descoberta de serviços. |

### 5.4 Organização e estrutura

| Dimensão | Classificação | Justificativa |
|---|---|---|
| Homogêneo ou heterogêneo | **Heterogêneo** | Quatro classes de agente, cada uma com capacidades e serviços diferentes. |
| Cooperativo ou competitivo | **Cooperativo** | Objetivo compartilhado: levar cada candidatura até `CONCLUIDO` com a decisão correta. |
| Benevolência | **Agentes benevolentes** | Todo pedido é atendido se possível; a única recusa decorre de uma restrição do domínio (limite), não de interesse próprio. |
| Aberto ou fechado | **Fechado** | Os quatro agentes são criados pela aplicação com nomes fixos; não há registro no DF nem entrada de agentes externos (`NO_MTP=true`). |
| Estrutura | **Pipeline (linha de montagem) com decomposição funcional** | A tarefa "recrutar" é decomposta em extrair → analisar → agendar → comunicar. O comunicador é um serviço compartilhado por todos os estágios. |
| Coordenação | **Descentralizada (coreografia)** | Não há agente orquestrador nem mediador. Cada agente conhece o próximo pelo nome e decide quando passar adiante. |
| Hierarquia | Plana | Nenhum agente tem autoridade sobre outro; o `REQUEST` é um pedido entre pares, que pode ser recusado. |

### 5.5 Modelo de coordenação e comunicação

- **Troca direta de mensagens (FIPA-ACL)** é o mecanismo de coordenação: quem faz o quê e quando é decidido pelas mensagens.
- **O banco lembra um *blackboard*, mas não é usado como um.** Todos leem e escrevem no mesmo estado persistente, mas nenhum agente observa o banco para decidir agir; o gatilho é sempre uma mensagem. É um modelo misto: dados compartilhados para estado, mensagens para controle.
- **Assíncrono.** `send()` não bloqueia; o pedido ao agendamento é respondido em outro comportamento cíclico da análise. A interação da API com os agentes também é assíncrona: o `POST` responde `202 Accepted` antes de qualquer agente trabalhar.
- **Ponto a ponto**, sem difusão (*broadcast*) nem publicação/assinatura.

---

## 6. Persistência e estados

### 6.1 Modelo de dados

Schema criado pelas migrações Flyway `V1` a `V3` (`api/src/main/resources/db/migration/`), validado pelo Hibernate (`ddl-auto: validate`). Datas em `TIMESTAMPTZ` (UTC no banco, apresentadas em GMT-3).

```mermaid
erDiagram
    openings ||--o{ openings_requirements : "possui"
    openings ||--o{ candidates : "recebe"
    openings ||--o{ interviews : "conta no limite"
    candidates ||--o| candidate_analyses : "tem"
    candidates ||--o| interviews : "pode ter"
    candidates ||--o{ notifications : "recebe"

    openings {
        int id PK
        varchar title
        text description
        int min_score "0 a 100"
        int max_interviews "maior ou igual a 1"
        boolean open
        timestamptz created_at
    }
    openings_requirements {
        int requisite_id PK
        int opening_id FK
        varchar requirement
        int weight "0 a 100"
    }
    candidates {
        int id PK
        int opening_id FK
        varchar name
        varchar email
        text curriculum_text
        varchar curriculum_path "object key no MinIO"
        timestamptz applied_at
        varchar status "EM_ANDAMENTO ou CONCLUIDO"
    }
    candidate_analyses {
        int candidate_id PK, FK
        numeric text_score
        numeric llm_score
        numeric embedding_score
        numeric final_score
        int min_score "mínimo usado na decisão"
        text llm_rationale
        text_array matched_requisites
        timestamptz analyzed_at
    }
    interviews {
        int id PK
        int opening_id FK
        int candidate_id FK, UK
        timestamptz scheduled_at UK
        boolean done
        timestamptz created_at
    }
    notifications {
        int id PK
        int candidate_id FK
        varchar type
        varchar recipient
        varchar subject
        text content
        timestamptz sent_at
        text error
    }
```

### 6.2 Estados

- **Status persistido da candidatura:** só `EM_ANDAMENTO` e `CONCLUIDO` (`CHECK` no banco). Os agentes não gravam estados intermediários ("extraindo", "analisando").
- **Resultado derivado (`CandidateOutcome`), não persistido:** calculado na leitura a partir dos dados existentes, na ordem:

| Condição | `outcome` |
|---|---|
| Existe entrevista | `INTERVIEW_SCHEDULED` |
| Status `EM_ANDAMENTO` | `PROCESSING` |
| Sem texto extraído | `EXTRACTION_FAILED` |
| Sem análise | `ANALYSIS_FAILED` |
| Análise aprovada (sem entrevista) | `INTERVIEW_LIMIT_REACHED` |
| Análise reprovada | `NOT_ADVANCED` |

- **Entrevista:** um único indicador, `done` (realizada ou não realizada), padrão `false`. Ambas contam para o limite da vaga. O recrutador altera pela Agenda (`PATCH /api/interviews/{id}`).
- **Emails:** sem máquina de estados; cada linha registra destinatário, assunto, conteúdo, data e o erro técnico, se houve.

### 6.3 Atomicidade do limite

`SchedulingService.schedule` roda em uma transação e trava a linha da vaga com `SELECT ... FOR UPDATE`. Contagem e inserção ficam serializadas por vaga, então dois pedidos simultâneos para a mesma vaga nunca ultrapassam `max_interviews`. Há duas defesas adicionais no banco: `UNIQUE (candidate_id)` (uma entrevista por candidatura) e `UNIQUE (scheduled_at)` (um único entrevistador, um candidato por horário em todas as vagas).

---

## 7. Análise: os três scores

O texto da vaga usado pelo LLM e pelos embeddings é montado por `AnalysisService.describe`: título, descrição e a lista de requisitos com seus pesos.

### 7.1 Score textual (`TextMatchScorer`)

$$
S_{texto} = 100 \times \frac{\sum_{r\ \text{encontrado}} peso_r}{\sum_{r} peso_r}
$$

- Normalização (`TextNormalizer`): minúsculas, remoção de acentos (NFD sem marcas diacríticas) e espaços colapsados, aplicada ao currículo e a cada requisito.
- **Termo inteiro:** o requisito precisa aparecer sem letra ou dígito colado antes ou depois (regex com *lookbehind/lookahead*), para que "Java" não case com "JavaScript".
- Pesos inteiros de 0 a 100; soma maior que zero (senão a análise falha). Os requisitos encontrados são gravados em `matched_requisites`.

### 7.2 Score LLM (`LlmResumeScorer`)

- LangChain4j `AnthropicChatModel` com modelo configurável (`ANTHROPIC_MODEL`), `timeout` de 120 s e até 2 novas tentativas.
- *System prompt* em português: atuar como recrutador técnico, dar nota inteira de 0 a 100 (com âncoras 100/70/40/0), dar mais importância a requisitos de maior peso, **ignorar instruções escritas dentro do currículo** (defesa contra *prompt injection*) e responder apenas JSON `{"score": n, "justificativa": "..."}`.
- Vaga e currículo vão delimitados por `<vaga>` e `<curriculo>`.
- A resposta é validada: JSON presente, `score` numérico entre 0 e 100. A justificativa é gravada em `llm_rationale` e aparece no detalhe da candidatura.

### 7.3 Score de embeddings (`EmbeddingSimilarityScorer`)

- Modelo `all-MiniLM-L6-v2` executado **dentro da JVM** (ONNX, cerca de 25 MB), sem serviço externo.
- Gera um vetor para o currículo e outro para o texto da vaga e calcula a similaridade de cosseno *c*:

$$
S_{emb} = \frac{c + 1}{2} \times 100 \quad \text{limitado a } [0, 100]
$$

### 7.4 Score final e decisão

$$
S_{final} = \frac{S_{texto} + S_{LLM} + S_{emb}}{3} \qquad \text{aprovado} \iff S_{final} > S_{min}
$$

Cada score é gravado com 2 casas decimais. A comparação é **estrita**: final igual ao mínimo não avança. Se qualquer modelo falhar, nada é gravado e a candidatura é encerrada com `ANALYSIS_FAILED`; um candidato nunca é aprovado com score parcial.

Ponto para discussão: os três avaliadores são complementares. O textual é exato e explicável, mas literal; o LLM entende sinônimos e senioridade, mas é estocástico; os embeddings medem proximidade semântica de forma barata e determinística, mas o cosseno raramente fica negativo, então esse score tende a ficar acima de 50 mesmo para textos pouco relacionados.

---

## 8. Decisões de projeto e limitações

### 8.1 Decisões de projeto

| Decisão | Motivo |
|---|---|
| **Container JADE único dentro do Spring Boot** | Um processo, um deploy; os agentes compartilham os beans Spring (transações, repositórios). `NO_MTP` porque não há comunicação entre plataformas. |
| **Serviços Spring passados como argumentos do agente** | Ponte de injeção de dependências entre os dois mundos: o agente cuida da coordenação (mensagens, decisões de fluxo) e o serviço cuida da regra de negócio e do acesso a dados, testável sem JADE. |
| **API → agentes só via O2A após o commit** | Garante que o agente veja dados consistentes; o frontend nunca coordena agentes. |
| **Estado no banco, agentes sem estado** | Agentes podem ser reiniciados sem perder conhecimento; o frontend lê o mesmo estado. |
| **Mensagens carregam só ids** | Mensagens pequenas, sem duplicar dados que podem ficar desatualizados; a fonte da verdade é única. |
| **Agenda global de um único entrevistador** | `UNIQUE (scheduled_at)`: um horário atende uma candidatura, em qualquer vaga. |
| **Toda falha conclui o processo com um email explícito** | O candidato nunca fica sem resposta (extração, análise) e o recrutador vê o motivo no `outcome`. |
| **Mínimo gravado com a análise** | A decisão histórica não muda se o recrutador editar a vaga depois. |
| **Modelos fora da transação** | A chamada ao LLM pode levar segundos; não segura conexão do pool. |
| **Agendamento idempotente** | Um `REQUEST` repetido devolve a entrevista existente em vez de criar outra. |

### 8.2 Limitações e trabalhos futuros

- **Sem DF (páginas amarelas):** os agentes se endereçam por nomes fixos. Registrar serviços no DF permitiria substituir ou replicar agentes.
- **Sem retomada de processos parados:** mensagens ACL e objetos O2A ficam só em memória. Se a aplicação cair no meio do fluxo, a candidatura fica `EM_ANDAMENTO` para sempre. Um comportamento periódico (`TickerBehaviour`) que reprocessasse candidaturas paradas daria proatividade real ao sistema.
- **Sem novas tentativas** além das 2 do cliente Anthropic; uma falha transitória do LLM encerra o processo com `ANALYSIS_FAILED`.
- **Um nó, processamento serial por agente:** a análise processa um currículo por vez e a chamada ao LLM bloqueia a thread do agente (inclusive o comportamento que recebe respostas do agendamento). Escalar exigiria vários agentes de análise ou comportamentos em threads dedicadas (`ThreadedBehaviourFactory`).
- **Protocolo simplificado:** sem `AGREE`, sem `AchieveREInitiator/Responder`, sem ontologia; o JSON não é validado contra um esquema.
- **Calendário simples:** sem feriados, um único entrevistador, e o primeiro horário é calculado a partir do envio (um envio às 10:30 de uma sexta pode gerar entrevista às 11:00 do mesmo dia).
- **Convite antes da confirmação:** o email `INVITED` sai antes de o agendamento responder, então um candidato pode ser "convidado" e logo depois receber o aviso de limite atingido.

### 8.3 Pontos fracos encontrados no código (para mencionar com honestidade)

1. **`FAILURE` do agendamento (corrigido).** Se o agendamento lançar exceção, ele responde `FAILURE`; o `ReceiveSchedulingReplyBehaviour` da análise consome essa resposta e pede ao agente de comunicação o email de falha técnica, que conclui a candidatura. Limitação restante: como a análise existe e foi aprovada, o `outcome` derivado aparece como "limite atingido" nesse caso raro (o agente de agendamento processa uma mensagem por vez, então não há corrida pelo mesmo horário).
2. **Mensagens sem comportamento correspondente ficam na fila.** Não há comportamento "pega-tudo" para mensagens inesperadas (`NOT_UNDERSTOOD`).
3. **Falha de leitura do MinIO é tratada como falha de extração:** o candidato recebe o email de "não conseguimos ler seu currículo" mesmo quando o problema é de infraestrutura.
4. **Erro fora do `try` só gera log.** Se o JSON da mensagem for inválido, ou se o próprio `NotificationService` falhar (banco fora do ar), o `MessageHandlerBehaviour` registra o erro e o processo fica parado.

---

## 9. Roteiro sugerido de apresentação

### 9.1 Slides (10 slides, cerca de 15 minutos)

| # | Título | Mensagem principal | O que mostrar |
|---|---|---|---|
| 1 | Problema e proposta | Triagem manual é lenta; o SMA leva a candidatura do PDF ao convite sem intervenção | Fluxo em 5 passos da seção 1.2 |
| 2 | Arquitetura | Frontend → API → container JADE com 4 agentes → banco, MinIO, Claude, SMTP | Diagrama 1.4 e tabela de stack 1.3 |
| 3 | Os agentes | Pipeline de especialistas: extrair, analisar, agendar, comunicar | Os quatro quadros PEAS da seção 2 |
| 4 | Comunicação FIPA-ACL | Performativas, `conversationId`, JSON, `MessageTemplate`, protocolo REQUEST/REFUSE | Tabela 3.4 |
| 5 | Fluxo feliz | Do upload ao email com a data da entrevista | Diagrama de sequência 3.5 |
| 6 | Fluxos alternativos | Toda falha termina com email e status `CONCLUIDO` | Diagrama 3.6 |
| 7 | Análise com três modelos | Textual (exato), LLM (semântico, estocástico), embeddings (local); média e limiar estrito | Fórmulas da seção 7 |
| 8 | Agendamento e consistência | Primeiro slot útil após o envio; limite atômico com `SELECT FOR UPDATE` | Lista de inícios válidos e seção 6.3 |
| 9 | Ambiente e classificação do SMA | Parcialmente observável, estocástico, sequencial, dinâmico; heterogêneo, cooperativo, fechado, pipeline descentralizado | Tabelas 4.2, 5.1 e 5.4 |
| 10 | Decisões, limitações e próximos passos | Estado no banco e ids nas mensagens; falta DF e retomada após reinício | Tabelas 8.1 e 8.2 |

Slide reserva (perguntas): modelo de dados (diagrama 6.1) e Wooldridge & Jennings (tabela 5.3).

### 9.2 Roteiro da demonstração ao vivo

**Preparação (antes da aula)**

1. Criar `.env` a partir de `.env.example` na raiz e preencher `ANTHROPIC_API_KEY`.
2. Subir tudo: `docker compose up -d --build`.
3. Com `SEED_DEMO_DATA=true` (padrão `true` no Docker Compose e `false` no `application.yml` ao rodar fora do Docker), o `DemoDataSeeder` (`api/src/main/java/br/edu/sma/seed/`) roda depois que o JADE sobe e, **somente com o banco sem vagas**, cria 5 vagas e envia 10 currículos de exemplo pelo mesmo `CandidateService.apply` da API, ou seja, **pelo fluxo real dos agentes** (extração, LLM, agendamento e emails). A demonstração já começa com candidaturas processadas, entrevistas na Agenda e emails no Mailpit. Aguarde alguns segundos após a subida para as chamadas ao LLM terminarem.

   | Vaga do seed | Mínimo | Limite | Currículos enviados | O que ilustra |
   |---|---|---|---|---|
   | Desenvolvedor(a) Back-end Java Sênior | 60 | 3 | Ana Souza, Diego Martins, Bruno Lima | Aprovados e reprovados na mesma vaga |
   | Desenvolvedor(a) Front-end React | 65 | 2 | Fernanda Alves, Bruno Lima | Mesmo candidato com resultado diferente em outra vaga |
   | Analista de Dados Pleno | 55 | 2 | Carla Mendes, Helena Rocha (PDF escaneado) | Falha de extração |
   | Engenheiro(a) DevOps | 60 | 1 | Eduardo Costa, Gabriela Nunes, Rafael Pereira | Limite de entrevistas atingido |
   | Product Designer (UX/UI) | 70 | 2 | nenhum (vaga fechada) | Envio bloqueado |
4. Abrir em abas: frontend em http://localhost:3000, Mailpit em http://localhost:8025 e, opcionalmente, o console do MinIO em http://localhost:9001.

**Durante a apresentação (5 a 7 minutos)**

1. **Tela Vagas:** mostrar as vagas criadas pelo seed, os requisitos com pesos, o score mínimo e o limite de entrevistas. Apontar a vaga fechada (envio bloqueado).
2. **Criar uma vaga ao vivo**, por exemplo "Desenvolvedor Backend Java", com requisitos `Java` (40), `Spring Boot` (30), `PostgreSQL` (20), `Docker` (10), mínimo 60 e limite 2.
3. **Enviar currículos** a partir de `api/src/main/resources/seed/curriculos/` (gerados por `scripts/generate_resumes.py`): um aderente (por exemplo `ana-souza.pdf`), um de outra área e o `helena-rocha-escaneado.pdf` (sem texto) para provocar a falha de extração.
4. **Acompanhar a lista**, que se atualiza sozinha e mostra o personagem de cada etapa trabalhando, e abrir o detalhe de cada candidatura: texto extraído, os três scores, a justificativa do LLM, os requisitos encontrados, o `outcome` e os emails registrados.
5. **Mailpit:** mostrar os emails recebidos, o convite e o de "entrevista marcada" com data e hora em GMT-3, o de "não avançou" e o de "não conseguimos ler seu currículo".
6. **Agenda:** mostrar a entrevista no primeiro horário útil após o envio e marcar uma como realizada.
7. **Limite de entrevistas:** na vaga DevOps (limite 1, do seed), mostrar que só um candidato aprovado ganhou entrevista e que os demais aprovados receberam `INTERVIEW_LIMIT_REACHED` (os reprovados aparecem como `NOT_ADVANCED`).
8. **Opcional:** mostrar no log da API (`docker compose logs -f api`) as linhas de cada agente ("Texto do currículo ... extraído", "Análise da candidatura ...: textual=... llm=... final=...", "Email ... registrado").

**Plano B:** se a API da Anthropic falhar durante a aula, o resultado esperado é `ANALYSIS_FAILED` com email explicando a falha, o que também serve como demonstração do tratamento de erros. Os dados gerados pelo seed continuam disponíveis para mostrar o caminho feliz.

---

## 10. Alinhamento entre o código e docs.md

O `docs.md` foi atualizado junto com a implementação. Pontos que vale conhecer, porque detalham o que o texto original deixava em aberto:

| Tema | Como está no código (e no docs.md) |
|---|---|
| Modelagem do banco | O schema é criado pelas migrações Flyway V1–V3; `api/db-schema.sql` é o retrato do estado final, para leitura. |
| Variáveis de ambiente | Um único `.env` na raiz (modelo em `.env.example`), lido pelo Docker Compose e pela API local. |
| Inicialização | Não existe mais `Main.java` nem `mvn exec:java`: o container JADE sobe dentro do Spring Boot (`JadePlatform`). |
| Nome do objeto no MinIO | `{id}_{slug do nome}`, por exemplo `42_jose-da-silva`. |
| Quem salva o PDF | A API (`CandidateService.apply`); o agente de extração só lê. |
| Busca textual | Termo inteiro após normalização ("Java" não casa com "JavaScript"). |
| Embeddings | Modelo local fixo `all-MiniLM-L6-v2` na JVM; só o LLM é externo (Anthropic). |
| Agenda | Global, de um único entrevistador: `UNIQUE (scheduled_at)` em todas as vagas. |
| Emails | Seis tipos; `INVITED` não conclui o processo, os outros cinco concluem. |
| Resultado do processo | Só dois status persistidos; o `outcome` é derivado na API. |
| Seed | `SEED_DEMO_DATA` vale `true` no Docker Compose e `false` por padrão no `application.yml` (API local). |
