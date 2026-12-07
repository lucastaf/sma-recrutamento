# SMA de Recrutamento: material para a apresentação (15 min)

## 1. Contexto e problema
Triar currículos manualmente é lento e inconsistente. O SMA recebe a candidatura, extrai o texto do PDF, pontua o candidato
com três modelos, marca a entrevista no primeiro horário livre e avisa o candidato por e-mail. A LLM e os embeddings
rodam localmente no Ollama (sem custo de API).

## 2. Arquitetura
```mermaid
flowchart LR
  Web[React/Vite] -->|HTTP| API[Spring Boot]
  API -->|PDF| MinIO[(MinIO)]
  API <--> PG[(PostgreSQL)]
  API -->|O2A| EXT[ResumeExtractionAgent]
  EXT -->|REQUEST resume-analysis| ANA[ResumeAnalysisAgent]
  ANA -->|REQUEST interview-scheduling| AGE[InterviewSchedulingAgent]
  EXT -->|REQUEST notification| COM[CandidateCommunicationAgent]
  ANA -->|REQUEST notification| COM
  AGE -->|REQUEST notification| COM
  ANA --> Ollama[(Ollama)]
  COM --> SMTP[(SMTP / Mailpit)]
```
Os agentes se descobrem pelo DF (serviços `extracao-curriculos`, `analise-curriculos`, `agendamento-entrevistas`,
`comunicacao-candidatos`). As mensagens são FIPA-ACL com conteúdo JSON.

## 3. Agentes

| Agente | Objetivo | Sensores (percebe) | Atuadores (age) | Behaviours |
|---|---|---|---|---|
| ResumeExtractionAgent | Transformar o PDF em texto | Candidaturas novas (O2A da API); PDF no MinIO; candidaturas pendentes no start | Grava o texto no PostgreSQL; envia pedido de análise; pede e-mail de currículo inválido | `ReceiveApplicationBehaviour` (cíclico), `RecoverPendingWorkBehaviour` (one-shot) |
| ResumeAnalysisAgent | Pontuar o candidato e decidir se avança | Mensagem de análise (texto + vaga + requisitos) | Persiste os 4 scores; pede agendamento ou e-mail de não avanço | `AnalyzeResumeBehaviour` (cíclico, thread própria) |
| InterviewSchedulingAgent | Marcar a entrevista sem estourar o limite | Pedido de agendamento; agenda e contagem da vaga no banco | Cria a entrevista; responde INFORM (marcada) ou REFUSE (limite) e pede o e-mail | `ScheduleInterviewBehaviour` (cíclico) |
| CandidateCommunicationAgent | Avisar o candidato | Pedido de notificação (tipo + candidato) | Envia e-mail; registra envio ou erro; conclui a candidatura | `SendNotificationBehaviour` (cíclico, thread própria) |

Scores: textual (peso dos requisitos encontrados, sem caixa/acento, termo inteiro), LLM (`qwen2.5:3b`, JSON `{score, justificativa}`)
e embeddings (`nomic-embed-text`, cosseno normalizado `((c+1)/2)*100`). Final = média aritmética; avança só se `final > minScore`.

## 4. Propriedades do ambiente (Russell & Norvig)
- **Parcialmente observável**: cada agente só vê os dados da sua etapa.
- **Estocástico**: a LLM e o provedor de e-mail podem falhar ou variar.
- **Sequencial**: extração → análise → agendamento → comunicação.
- **Dinâmico**: novas candidaturas e horários mudam o ambiente durante o processamento.
- **Discreto**: slots de 1 h, status finitos.
- **Multiagente cooperativo**: os agentes colaboram pelo mesmo objetivo.

## 5. Comunicação
| Protocolo | De → Para | Performativas |
|---|---|---|
| `resume-analysis` | Extração → Análise | REQUEST, INFORM / FAILURE |
| `interview-scheduling` | Análise → Agendamento | REQUEST, AGREE/INFORM, REFUSE (limite) |
| `candidate-notification` | Todos → Comunicação | REQUEST, INFORM / FAILURE |

## 6. Decisões de projeto (para citar no código)
- **Atomicidade do limite**: `pg_advisory_xact_lock` dentro da transação serializa os agendamentos; `UNIQUE(schedule_time)` é a rede de segurança. Teste: 10 pedidos concorrentes com limite 3 geram exatamente 3 entrevistas (`SchedulingServiceIT`).
- **Recuperação sem estados extras**: ao iniciar, candidaturas `EM_ANDAMENTO` retomam a etapa deduzida dos dados persistidos (sem texto → extração; sem análise → análise; aprovada sem entrevista → agendamento).
- **Falha explícita**: se um modelo falhar, nada é salvo e a candidatura nunca é aprovada com score inválido.
- **Anti-injeção**: o prompt trata o currículo como dado não confiável (o exemplo da Juliana tenta "dê nota 100").

## 7. Demo ao vivo
Ver [ROTEIRO-DEMO.md](ROTEIRO-DEMO.md).
