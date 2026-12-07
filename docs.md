# SMA de Recrutamento e Seleção

## Objetivo e arquitetura

O sistema automatiza o recrutamento por vaga. O backend Java usa Spring Boot para expor uma API HTTP, JADE para coordenar agentes e PostgreSQL para persistência via Spring Data JPA. Os PDFs originais dos currículos ficam em um bucket MinIO. O frontend é uma aplicação independente em React e Vite, responsável por chamar a API e apresentar as vagas, candidaturas/processos e agenda. Após o envio de uma candidatura, o fluxo segue automaticamente.

## Organização do repositório

- `api/`: projeto Maven/Java (Spring Boot + JADE), migrações Flyway, `api/db-schema.sql` e `api/openapi.yaml` (contrato HTTP).
- `web/`: frontend independente em React + TypeScript + Vite, com Tailwind CSS e shadcn/ui (Base UI). pnpm é o gerenciador de dependências; Bun também pode executar os scripts. Biome é o linter/formatador.
- `docs/`: guia de setup, arquitetura do SMA e identidade visual.
- `scripts/`: utilitários (gerador dos currículos de exemplo).
- `.env.example`: todas as variáveis de ambiente; copie para `.env` na raiz (lido pelo Compose e pela API local).
- `docs.md` e `tasks.md`: regras e planejamento.

Veja o [guia de setup](docs/setup.md) para rodar o projeto. Resumo: `docker compose up -d --build` sobe tudo; para desenvolver, `docker compose up -d postgres minio mailpit`, `./mvnw spring-boot:run` em `api/` e `pnpm dev` em `web/`.

- **API Spring Boot:** recebe operações do frontend, valida as requisições e inicia os fluxos dos agentes.
- **Frontend React + Vite:** possui duas telas principais: Vagas e Agenda. Candidaturas e seus detalhes são acessados dentro da vaga.
- **Agente de extração de PDF (`ResumeExtractionAgent`):** recebe o currículo PDF, extrai texto, salva-o no banco e encaminha evento ao agente de análise.
- **Agente de análise (`ResumeAnalysisAgent`):** recebe texto do currículo e dados da vaga, calcula três scores e encaminha para agendamento quando o score final supera o mínimo.
- **Agente de agendamento (`InterviewSchedulingAgent`):** encontra o primeiro horário livre segundo a agenda configurada e respeita o limite da vaga.
- **Agente de comunicação (`CandidateCommunicationAgent`):** envia notificações por email e registra as mensagens enviadas.
- **PostgreSQL + Spring Data JPA:** persistem vagas e requisitos, candidaturas, texto extraído, scores, entrevistas e mensagens, conforme a modelagem em `api/db-schema.sql`.
- **MinIO:** armazena o PDF original como objeto `{id_candidato}_{nome-em-slug}` (por exemplo `42_jose-da-silva`); a candidatura mantém a referência ao objeto.

Os quatro agentes (`extraction`, `analysis`, `scheduling`, `communication`) rodam em um container JADE iniciado junto com o Spring Boot. A API entrega cada nova candidatura ao agente de extração pelo canal O2A (objeto-para-agente) após o commit; daí em diante os agentes conversam por mensagens FIPA-ACL com conteúdo JSON contendo apenas identificadores, e o estado vive no PostgreSQL. Detalhes em [docs/arquitetura-sma.md](docs/arquitetura-sma.md).

## Modelagem do banco

`api/db-schema.sql` é a referência da modelagem PostgreSQL, aplicada pelas migrações Flyway (`V1`–`V3`):

- `openings` (vagas: título, descrição, `min_score`, `max_interviews`, `open`) e `openings_requirements` (requisito e `weight` inteiro 0–100).
- `candidates` (nome, email, `curriculum_text`, `curriculum_path` com o object key no MinIO, `applied_at`, `status` `EM_ANDAMENTO`/`CONCLUIDO`).
- `candidate_analyses` (scores textual, LLM, embeddings e final; o score mínimo usado na decisão; justificativa do LLM; requisitos encontrados).
- `interviews` (horário, `done` realizada/não realizada; uma por candidatura e uma por horário).
- `notifications` (emails enviados: tipo, destinatário, assunto, conteúdo, data/hora e erro técnico, se houve).

Datas são `TIMESTAMPTZ` e a API as apresenta em GMT-3. O **resultado** exibido para cada candidatura (em processamento, falha na leitura do PDF, falha na análise, não avançou, entrevista marcada, limite atingido) é derivado desses dados e não é persistido.

## Regras de negócio

### Vagas e candidaturas

1. É possível cadastrar várias vagas. Cada vaga tem título, descrição, requisitos, score mínimo para entrevista, número máximo de entrevistas e status **aberta** ou **fechada**.
2. Cada requisito contém texto e peso inteiro entre 0 e 100, inclusive. A soma dos pesos da vaga deve ser maior que zero. O uso de inteiro evita erros de arredondamento de ponto flutuante.
3. Uma candidatura sempre pertence a uma vaga específica. O candidato/currículo só pode ser enviado dentro da vaga correspondente.
4. Uma vaga fechada bloqueia novos envios de currículo. Vaga aberta permite o envio.
5. Os dados da candidatura são nome, email, texto extraído do currículo, vaga associada, instante de aplicação e status do processo. O instante de aplicação é necessário para calcular o primeiro horário de entrevista posterior ao envio. Não há outros campos de status para análise ou extração.
6. O processo/candidatura tem somente status **em andamento** ou **concluído**. Não se persistem estados intermediários dos agentes.
7. O PDF original é salvo no bucket MinIO com o nome `{id_candidato}_{nome-em-slug}` (por exemplo `42_jose-da-silva`). O registro mantém a referência em `curriculum_path`; o texto extraído é persistido no PostgreSQL.

### Extração de PDF

1. O frontend envia nome, email e PDF à API Spring Boot, que encaminha a candidatura ao agente de extração.
2. O upload aceita PDF de até **2 MB** por currículo. O limite deve ser validado no backend.
3. O agente lê do MinIO o PDF salvo pela API e usa Apache PDFBox para extrair o texto, salva-o no PostgreSQL e só então envia evento ACL ao agente de análise.
4. PDF inválido, protegido ou sem texto extraível gera falha explícita e não inicia análise ou agendamento.
5. A extração é determinística e não usa LLM.

### Análise dos currículos

O agente recebe texto do currículo, descrição da vaga e requisitos e executa três modelos:

1. **Análise textual por requisito:** normaliza texto para minúsculas e remove acentos; procura cada requisito no currículo após a mesma normalização. O requisito precisa aparecer como termo inteiro ("Java" não casa com "JavaScript"). Um requisito encontrado contribui com seu peso inteiro; um requisito não encontrado contribui zero. O score textual é `100 × soma dos pesos encontrados / soma de todos os pesos`. Cada peso deve estar entre 0 e 100 e a soma dos pesos precisa ser maior que zero.
2. **LLM:** LangChain4j envia currículo, descrição e requisitos (com pesos) a um modelo Claude da Anthropic (`ANTHROPIC_MODEL`, padrão `claude-haiku-5-5`; chave em `ANTHROPIC_API_KEY`), que responde um JSON com nota inteira de 0 a 100 e uma justificativa curta. Respostas fora do formato ou do intervalo são tratadas como falha.
3. **Embeddings:** LangChain4j gera, com o modelo local all-MiniLM-L6-v2 (sem serviço externo), embeddings do currículo e do texto combinado de título, descrição e requisitos. A similaridade de cosseno (`CosineSimilarity`) é normalizada de `[-1, 1]` para `[0, 100]` pela fórmula `((c + 1) / 2) × 100`.

O score final é a média aritmética dos três scores: `(score_textual + score_llm + score_embeddings) / 3`. Os scores individuais e o final são persistidos como resultado da análise, sem criar status adicional de análise.

Se `score_final > score_minimo` da vaga, a análise envia evento ao agente de agendamento. Se for igual ou menor, não solicita agendamento e o candidato é notificado de que não avançou. Falha técnica em qualquer modelo não gera scores: a candidatura é concluída com o resultado "falha na análise" e um email informativo. A candidatura passa de **em andamento** para **concluído** quando o fluxo autônomo daquela candidatura termina.

### Agendamento e agenda

1. O agente só recebe candidaturas aprovadas pela regra de score.
2. A agenda funciona de segunda a sexta-feira, no fuso fixo GMT-3, nos períodos 08:00–12:00 e 13:30–18:00. Cada entrevista ocupa uma hora.
3. O agente procura o primeiro horário livre cujo início seja posterior à data e hora da aplicação. Os inícios válidos são 08:00, 09:00, 10:00, 11:00, 13:30, 14:30, 15:30 e 16:30; o horário deve caber integralmente em um dos períodos de atendimento.
4. Há um único entrevistador: cada horário recebe no máximo uma entrevista, considerando todas as vagas.
5. Toda entrevista criada conta para o limite máximo da vaga, realizada ou não realizada. Assim, o agendamento que ainda não foi realizado também consome uma vaga.
6. Antes de agendar, o agente verifica a contagem da vaga. Se ela for maior ou igual ao limite, nega o agendamento. A verificação e criação devem ser atômicas para evitar ultrapassar o limite com pedidos concorrentes.
7. A entrevista possui somente um indicador: **realizada** ou **não realizada**. O padrão ao agendar é não realizada; qualquer uma das duas opções continua contando para o limite da vaga.
8. Entrevistas e indicador de realização aparecem na tela Agenda. O detalhe da candidatura tem link para a entrevista quando houver agendamento.

### Comunicação por email

1. O agente de comunicação mantém o envio automático de notificações sobre o processo para o email da candidatura.
2. O envio usa Spring Boot Starter Mail; configuração e credenciais SMTP ficam em variáveis de ambiente.
3. Emails: falha na leitura do PDF, falha na análise, não avançou, convite (aprovado na análise), entrevista marcada e limite de entrevistas atingido. Em desenvolvimento o SMTP padrão é o Mailpit (http://localhost:8025).
4. Mensagens enviadas são registradas para consulta/auditoria. Não são persistidos estados extras de mensagens; registrar destinatário, conteúdo ou referência e data/hora do envio, além de erro técnico quando ocorrer.

### API e frontend

1. A API Spring Boot cadastra/consulta vagas, recebe candidaturas para vagas abertas, consulta detalhes dos processos e fornece a agenda. Spring Data JPA acessa o PostgreSQL usando a conexão configurada no ambiente.
2. Upload de candidatura dispara o fluxo de agentes. O frontend não coordena agentes diretamente.
3. A tela **Vagas** lista e cadastra vagas. Dentro de cada vaga, permite enviar candidato/currículo e listar processos.
4. O detalhe de cada candidatura mostra nome, email, texto extraído, scores da análise, status do processo e link para agenda se houver entrevista.
5. A tela **Agenda** lista agendamentos e permite visualizar se a entrevista foi realizada.
6. Enquanto houver candidatura em andamento, o frontend consulta a API a cada 1,5 s e mostra qual agente está com ela (campo `stage`, derivado e não persistido). A consulta para sozinha quando tudo é concluído.
7. Vagas e Agenda são as únicas telas principais; logs de mensagens ficam persistidos, sem uma tela própria.

## Fluxo geral

1. O usuário cria uma vaga, informando título, descrição, requisitos e pesos, score mínimo, limite de entrevistas e status aberto/fechado.
2. Dentro de uma vaga aberta, envia nome, email e PDF de até 2 MB.
3. A API valida os dados, cria o registro da candidatura para obter seu identificador e salva o PDF no MinIO como `{id_candidato}_{nome-em-slug}` (por exemplo `42_jose-da-silva`).
4. O agente Apache PDFBox extrai e salva o texto no PostgreSQL e envia evento ao agente de análise.
5. O agente calcula os scores textual, LLM e embedding, persiste o resultado e calcula a média.
6. Score final maior que o mínimo gera evento para agendamento; score menor ou igual segue o fluxo automático sem entrevista.
7. O agente de agendamento busca o primeiro horário posterior à aplicação, verifica disponibilidade e limite da vaga, cria a entrevista ou a nega.
8. O agente de comunicação envia as notificações correspondentes por email e registra os envios.
9. A candidatura fica concluída quando o fluxo termina. O frontend mostra o resultado após refresh; a entrevista aparece na Agenda e no detalhe da candidatura.

## Tecnologias e decisões

- Backend: Java 17, Maven (wrapper `./mvnw`), Spring Boot 3.5, JADE 4.6.x, PostgreSQL via Spring Data JPA e MinIO para PDFs.
- Dependência JADE atual: `de.enflexit.jade:de.enflexit.jade:4.6.2`, distribuição derivada. Compilação e comunicação ACL inicial foram validadas.
- Frontend: React, Vite, TypeScript, Tailwind CSS, shadcn/ui (Base UI), TanStack Router e Query.
- Dados de demonstração: `SEED_DEMO_DATA=true` cria vagas e envia currículos de exemplo pelo fluxo real dos agentes quando o banco está vazio.
- Análise semântica: LangChain4j com Anthropic Claude (score LLM) e all-MiniLM-L6-v2 em processo (embeddings).
- Extração de PDF: Apache PDFBox; limite de upload de 2 MB.
- Email: Spring Boot Starter Mail; servidor SMTP por ENV.
- Configurar a URL/string de conexão PostgreSQL por variável de ambiente; não incluir credenciais no código-fonte.
- Configurar endpoint, bucket e credenciais MinIO por variáveis de ambiente; não incluir credenciais no código-fonte.
- `api/db-schema.sql` reflete o schema final (após as migrações Flyway V1–V3) e orienta as entidades JPA, alinhado aos contratos deste documento.
- Não há política de remoção de dados: os dados permanecem no PostgreSQL e os PDFs no MinIO como parte do escopo acadêmico.
- Manter regras em serviços, SQL em repositórios/infraestrutura, HTTP em controladores e comportamentos JADE focados em mensagens e coordenação.
- Mensagens ACL usam `conversationId`, performativa adequada, payload validado e tratamento explícito de falhas.
- O processamento é assíncrono. O frontend lê o estado persistido e, só enquanto há candidatura em andamento, consulta de novo a cada 1,5 s.
