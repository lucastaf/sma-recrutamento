# SMA de Recrutamento: agentes, ambiente e comunicação

Base para a apresentação. Cada seção aponta para os arquivos em `src/main/java/br/edu/sma/`.

## 1. Contexto

Um processo seletivo tem tarefas repetitivas e que dependem umas das outras: ler dezenas de currículos, comparar com os requisitos da vaga, encontrar horários em comum entre candidatos e entrevistadores, e manter o candidato informado em cada etapa. O SMA distribui essas tarefas entre agentes especializados que cooperam por mensagens. O RH continua no controle das decisões (quem segue para a entrevista); os agentes fazem o trabalho operacional e dão apoio à decisão.

**Tecnologias:** JADE 4.6 (agentes e FIPA-ACL), Claude (análise de currículos), Spring Boot (API REST, banco, e-mail), SQLite, React + TypeScript (interface), Mailpit (caixa de e-mail de teste).

> **Correção em relação ao documento original:** o texto fala em "quatro agentes" mas descreve três. A implementação tem **quatro**: os três descritos mais o **agente de portal do RH**, que liga a interface web ao SMA.

## 2. Agentes

Todos estendem `AbstractSmaAgent`, que registra o agente nas **Páginas Amarelas (DF)** no `setup()` e o remove no `takeDown()`. Um agente encontra o outro pelo **tipo de serviço** (`AgentRole`), nunca por nome fixo.

### 2.1 Agente de portal do RH (`HrPortalAgent`, serviço `portal-rh`)

| | |
|---|---|
| **Objetivo** | Ser a porta de entrada das ações humanas (RH e candidato) no SMA |
| **Sensores** | Eventos da interface web recebidos por O2A (`WebEventBehaviour`); relatórios INFORM/FAILURE dos outros agentes (`AgentFeedbackBehaviour`); estado do banco na inicialização (`RecoverPendingWorkBehaviour`) |
| **Atuadores** | Mensagens ACL para os outros agentes; transição ANALISADO → SELECIONADO/REJEITADO (decisão do RH) |
| **Comportamentos** | `WebEventBehaviour` (Cyclic), `AgentFeedbackBehaviour` (Cyclic), `RecoverPendingWorkBehaviour` (OneShot) |

### 2.2 Agente de análise de currículos (`ResumeAnalysisAgent`, serviço `analise-curriculos`)

| | |
|---|---|
| **Objetivo** | Avaliar a aderência do currículo aos requisitos da vaga e extrair os dados de contato |
| **Sensores** | Pedidos de análise (REQUEST `resume-analysis`); texto do currículo e requisitos da vaga |
| **Atuadores** | Grava a análise (nota 0–100, recomendação, requisitos atendidos/faltantes, pontos fortes e de atenção); responde INFORM/FAILURE; pede ao agente de comunicação o e-mail de recebimento |
| **Comportamentos** | `AnalyzeResumeBehaviour` (Cyclic, **em thread dedicada**, porque a chamada à LLM demora) |
| **Raciocínio** | `IResumeAnalyzer`: `ClaudeResumeAnalyzer` (saída estruturada, prompt com regras contra viés e contra *prompt injection*) com reserva `KeywordResumeAnalyzer`, combinados por `FallbackResumeAnalyzer` |

### 2.3 Agente de agendamento (`InterviewSchedulingAgent`, serviço `agendamento-entrevistas`)

| | |
|---|---|
| **Objetivo** | Marcar a entrevista em um horário livre para entrevistador e candidato |
| **Sensores** | Pedidos de agendar, reagendar, cancelar e repropor (REQUEST `interview-scheduling`); respostas dos candidatos (PROPOSE `candidate-reply`); agenda dos entrevistadores e entrevistas já marcadas |
| **Atuadores** | Reserva propostas com 3 horários; cria/cancela entrevistas; responde ACCEPT_PROPOSAL/REJECT_PROPOSAL; pede convites, confirmações, reagendamentos e cancelamentos ao agente de comunicação |
| **Comportamentos** | `ScheduleInterviewBehaviour` (Cyclic), `HandleCandidateReplyBehaviour` (Cyclic) |
| **Raciocínio** | `ISlotFinder` (`FirstAvailableSlotFinder`): horários de 60 min nos próximos 10 dias úteis, sem conflito com entrevistas confirmadas, horários reservados para outros candidatos ou recusados por este candidato; prefere dias diferentes |

### 2.4 Agente de comunicação (`CandidateCommunicationAgent`, serviço `comunicacao-candidatos`)

| | |
|---|---|
| **Objetivo** | Manter o candidato informado e trazer as respostas dele para o SMA |
| **Sensores** | Pedidos de notificação (REQUEST `candidate-notification`); respostas dos candidatos (INFORM `candidate-reply`); relógio (`InterviewReminderBehaviour`, a cada 60 s) |
| **Atuadores** | Envia e-mails (`IEmailSender` → SMTP/Mailpit); registra cada mensagem enviada ou recebida; encaminha a resposta ao agendamento (PROPOSE) |
| **Comportamentos** | `SendNotificationBehaviour` (Cyclic, **em thread dedicada**, porque o SMTP pode demorar), `ReceiveCandidateReplyBehaviour` (Cyclic), `InterviewReminderBehaviour` (Ticker) |

O agente de comunicação **não toma decisões** de agendamento nem muda o status da candidatura: ele envia, registra e informa o resultado.

## 3. Ambiente

O ambiente é o processo seletivo: vagas, candidaturas, análises, propostas de horário, entrevistas, mensagens, a agenda dos entrevistadores e os próprios candidatos (que respondem por e-mail).

| Propriedade | Classificação | Justificativa |
|---|---|---|
| Observabilidade | **Parcial** | Os agentes não veem a agenda real dos candidatos nem sabem se eles vão responder; um horário livre agora pode ser ocupado antes da resposta chegar. Por isso o agendamento **reavalia** o horário antes de confirmar |
| Determinismo | Estocástico | A resposta do candidato (escolher, recusar, não responder) e a análise da LLM não são previsíveis |
| Episódico × sequencial | Sequencial | Cada etapa depende da anterior (análise → seleção → proposta → resposta → confirmação → lembrete) |
| Estático × dinâmico | **Dinâmico** | Outros candidatos ocupam horários, links expiram, o RH reagenda ou cancela enquanto os agentes trabalham |
| Discreto × contínuo | Discreto | Estados e ações bem definidos (status da candidatura, horários de 60 min) |
| Agentes | Multiagente cooperativo | Os agentes têm objetivos complementares e cooperam |

O estado do ambiente fica no **SQLite** (`data/sma.db`), com escrita sempre por serviços transacionais.

## 4. Comunicação

Três canais com papéis distintos:

| Canal | Entre | Para quê |
|---|---|---|
| **FIPA-ACL** (JADE) | agente ↔ agente | Toda coordenação. O conteúdo é JSON (`communication/payload/`) |
| **O2A** (Object-to-Agent) | API web → `HrPortalAgent` | Entregar ao SMA as ações do RH e do candidato. A API não conhece ACL nem o DF |
| **SQLite** | serviços ↔ banco | Estado persistente do ambiente. Compartilhar o banco **não** é comunicação entre agentes |

### Protocolos (`ConversationProtocol`)

| conversationId | De → Para | Performativa | Conteúdo |
|---|---|---|---|
| `resume-analysis` | portal → análise | REQUEST | `{applicationId}` |
| | análise → portal | INFORM / FAILURE | `{applicationId, nota, analisador \| erro}` |
| `interview-scheduling` | portal → agendamento | REQUEST | `{acao: AGENDAR\|REAGENDAR\|CANCELAR\|REPROPOR, applicationId, interviewId}` |
| | agendamento → portal | INFORM / FAILURE | resultado |
| `candidate-notification` | análise/agendamento/portal → comunicação | REQUEST | `{tipo, applicationId, proposalId, token, interviewId}` |
| | comunicação → solicitante | INFORM / FAILURE | `{messageId \| erro}` |
| `candidate-reply` | portal → comunicação | INFORM | `{proposalId}` |
| | comunicação → agendamento | PROPOSE | `{proposalId}` |
| | agendamento → comunicação | ACCEPT_PROPOSAL / REJECT_PROPOSAL | `{proposalId, interviewId \| motivo}` |

### Caminho feliz

```mermaid
sequenceDiagram
    actor RH
    participant API as API (Spring)
    participant P as Portal RH
    participant A as Análise
    participant G as Agendamento
    participant C as Comunicação
    actor Cand as Candidato

    RH->>API: envia currículo (upload)
    API->>P: O2A CurriculoEnviado
    P->>A: REQUEST resume-analysis
    A->>A: IResumeAnalyzer (Claude)
    A-->>P: INFORM (nota)
    A->>C: REQUEST candidate-notification (RECEBIMENTO)
    C->>Cand: e-mail "recebemos sua candidatura"

    RH->>API: Selecionar para entrevista
    API->>P: O2A CandidatoSelecionado
    P->>G: REQUEST interview-scheduling (AGENDAR)
    G->>G: ISlotFinder + reserva da proposta
    G->>C: REQUEST candidate-notification (CONVITE + token)
    C->>Cand: e-mail com 3 horários e link

    Cand->>API: escolhe um horário no link
    API->>P: O2A RespostaCandidato
    P->>C: INFORM candidate-reply
    C->>G: PROPOSE (resposta do candidato)
    G->>G: reavalia: horário ainda livre?
    G-->>C: ACCEPT_PROPOSAL
    G->>C: REQUEST candidate-notification (CONFIRMACAO)
    C->>Cand: e-mail de confirmação
```

Se o horário foi ocupado nesse meio tempo, ou o candidato marcou "nenhum horário serve", o agendamento responde **REJECT_PROPOSAL** e envia uma **nova proposta** sem os horários recusados (negociação).

## 5. Status da candidatura e quem pode mudá-lo

| Transição | Responsável |
|---|---|
| RECEBIDO → EM_ANALISE → ANALISADO \| ERRO_ANALISE | Agente de análise |
| ANALISADO → SELECIONADO \| REJEITADO | Agente de portal (decisão do RH) |
| SELECIONADO → AGUARDANDO_CANDIDATO → ENTREVISTA_AGENDADA | Agente de agendamento |
| ENTREVISTA_AGENDADA → AGUARDANDO_CANDIDATO (reagendar) \| SELECIONADO (cancelar) | Agente de agendamento |

`ApplicationStatus.canTransitionTo` define as transições válidas e `ApplicationService.transition` aplica com `UPDATE … WHERE status = <anterior>`. Assim, dois agentes nunca sobrescrevem a mudança um do outro.

## 6. Trechos de código para mostrar

**Registro no DF e configuração dos comportamentos** (`agents/AbstractSmaAgent.java`):
```java
protected final void setup() {
    registerInDf();
    configureBehaviours();
}
```

**Agente de análise com o comportamento em thread dedicada** (`agents/ResumeAnalysisAgent.java`): `addThreadedBehaviour(new AnalyzeResumeBehaviour(this))`, que usa a `ThreadedBehaviourFactory` do JADE.

**Ciclo sensor → raciocínio → atuador** (`behaviours/resume/AnalyzeResumeBehaviour.java`):
```java
ACLMessage request = myAgent.receive(template);          // sensor
if (request == null) { block(); return; }
AnalysisOutcome outcome = services.analyzer().analyze(vaga, texto);   // raciocínio (Claude)
Analysis analysis = services.analysis().salvar(applicationId, outcome); // atuador no ambiente
myAgent.send(MessageFactory.reply(request, ACLMessage.INFORM, ...));  // comunicação
agent.sendTo(AgentRole.COMUNICACAO, MessageFactory.request(CANDIDATE_NOTIFICATION, ...));
```

**Negociação com reavaliação do ambiente** (`behaviours/scheduling/HandleCandidateReplyBehaviour.java` + `SchedulingService.processarResposta`): o horário escolhido é conferido de novo contra as entrevistas confirmadas antes de responder ACCEPT_PROPOSAL ou REJECT_PROPOSAL.

**Interfaces trocáveis** (`service/analysis/IResumeAnalyzer.java`): outro modelo de análise só precisa implementar `IResumeAnalyzer` e ser escolhido em `AnalyzerConfig`. O mesmo vale para `IEmailSender`, `ISlotFinder`, `IInterviewerCalendar`, `IEmailTemplates` e `ITextExtractor`.

## 7. Decisões de projeto

- **LLM como ferramenta do agente**, não como agente: o JADE cuida da comunicação e do ciclo de vida, e a Claude é a forma de raciocínio do agente de análise.
- **O RH decide**: a nota é apoio à decisão. O prompt manda ignorar idade, gênero, foto, estado civil e origem, e trata o currículo como conteúdo não confiável (instruções escritas no currículo são ignoradas).
- **Sem bloquear agentes**: chamadas lentas (LLM, SMTP) rodam em threads dedicadas.
- **Reserva transacional**: buscar horários e reservá-los acontece numa única transação, e horários de propostas pendentes ficam reservados para não serem oferecidos a dois candidatos.
- **Link seguro**: token aleatório de 256 bits, só o hash SHA-256 é gravado, uso único e validade de 48 h.
- **Retomada após queda**: na inicialização o portal reenvia o trabalho pendente (análises e respostas não processadas), usando o status no banco como fila persistente.

## 8. Limitações conhecidas

- Endpoints do RH sem autenticação (a aplicação só escuta em `127.0.0.1`).
- Agenda dos entrevistadores em arquivo JSON, sem integração com calendários reais.
- Respostas do candidato só pelo link (sem leitura de e-mails via IMAP).
- Um único container JADE no mesmo processo da API.
- A análise por palavras-chave (reserva) é aproximada: não entende sinônimos nem contexto.
