# Tarefas do projeto

## Concluído

- [x] Criar estrutura inicial Maven e pacotes dos agentes JADE.
- [x] Criar os agentes iniciais de análise, agendamento e comunicação.
- [x] Configurar Java 17 e JADE derivado 4.6.2 no Maven.
- [x] Compilar o projeto com `mvn clean compile`.
- [x] Implementar uma troca ACL de pedido/resposta entre `resume` e `scheduling`.
- [x] Executar a aplicação e observar a inicialização dos agentes e a resposta ACL.
- [x] Mover o projeto Maven, fontes Java, configurações JADE e schema para `api/`.
- [x] Criar o frontend independente em `web/` usando o template Vite React + TypeScript.
- [x] Configurar pnpm como gerenciador, Bun para executar scripts e Biome para lint/formatação.

## Contratos definidos

- [x] Usar Spring Boot na API HTTP Java e React/Vite no frontend independente.
- [x] Restringir status de candidatura a em andamento/concluído, de vaga a aberta/fechada e entrevista a realizada/não realizada.
- [x] Agendar de segunda a sexta, GMT-3, 08:00–12:00 e 13:30–18:00, com slots de uma hora após a aplicação.
- [x] Contar todas as entrevistas da vaga para o limite, inclusive as não realizadas.
- [x] Normalizar busca textual para minúsculas sem acentos e usar peso inteiro entre 0 e 100.
- [x] Configurar provedor/credenciais LLM e SMTP via ambiente; definir modelo/prompt LLM durante implementação.
- [x] Usar Apache PDFBox com limite de 2 MB e Spring Boot Starter Mail para email.
- [x] Usar PostgreSQL via Spring Data JPA e manter a string de conexão no ambiente.
- [x] Armazenar PDFs de currículo no MinIO com nome `{id_candidato}_{nome_candidato}`.
- [x] Manter dados persistidos sem política de remoção.
- [x] Atualizar processos no frontend somente por refresh da página.

## Backend Spring Boot e API

- [x] Integrar Spring Boot ao backend Java sem acoplar uma interface gráfica Java.
- [ ] Definir e implementar endpoints HTTP para vagas, candidaturas/processos e agenda.
- [x] Implementar cadastro/consulta/edição/exclusão de vagas e manutenção de requisitos com título, descrição, pesos, score mínimo, máximo de entrevistas e status aberto/fechado.
- [ ] Implementar envio e consulta de candidatura sempre vinculada a uma vaga específica.
- [ ] Bloquear no backend novos uploads para vagas fechadas.
- [ ] Validar dados de entrada e limitar o PDF recebido a 2 MB.
- [ ] Iniciar o fluxo JADE após a API aceitar uma candidatura e retornar uma resposta apropriada ao processamento assíncrono.
- [ ] Configurar CORS para React/Vite e padronizar respostas de erro da API.

## Modelos, PostgreSQL e MinIO

- [ ] Modelar vaga, requisito, candidatura (incluindo instante `appliedAt`), análise, entrevista e mensagem.
- [ ] Revisar `api/db-schema.sql` e alinhá-lo aos contratos atuais sem descartar a modelagem já existente.
- [ ] Corrigir/confirmar tipos e restrições do schema, incluindo peso inteiro entre 0 e 100, email/status da candidatura, score da análise, chave primária de requisitos e chaves estrangeiras de entrevistas.
- [ ] Usar peso inteiro entre 0 e 100 por requisito e validar a soma positiva dos pesos da vaga.
- [ ] Implementar status de candidatura restrito a `EM_ANDAMENTO` e `CONCLUIDO`.
- [ ] Implementar status de vaga restrito a `ABERTA` e `FECHADA`.
- [ ] Modelar entrevista somente com indicador realizada/não realizada, iniciando como não realizada.
- [ ] Não criar estados persistidos adicionais para agentes, análise ou mensagens.
- [ ] Mapear entidades com Spring Data JPA para o schema PostgreSQL e criar/ajustar índices e estratégia de migração.
- [ ] Implementar repositórios JPA e transações; manter consultas de persistência fora dos agentes e controladores.
- [ ] Configurar a string de conexão PostgreSQL por variável de ambiente.
- [ ] Integrar cliente MinIO e configurar endpoint, bucket e credenciais via ambiente.
- [ ] Persistir PDF no bucket MinIO com nome `{id_candidato}_{nome_candidato}` e registrar o object key em `curriculum_path`.
- [ ] Garantir que upload para MinIO e criação da candidatura sejam tratados com erros coerentes, sem adicionar estados persistidos além dos definidos.
- [ ] Persistir o texto extraído do PDF junto à candidatura/vaga.
- [ ] Persistir os três scores e o score final, sem status de análise.
- [ ] Persistir logs de mensagens com destinatário, conteúdo/referência, data/hora e erro técnico quando houver, sem máquina de estados de mensagem.
- [ ] Manter os dados no PostgreSQL e os PDFs no MinIO; não implementar política ou fluxo de remoção de dados.

## Agente de extração de PDF

- [ ] Implementar o agente JADE de extração de currículo.
- [ ] Encaminhar o PDF e os dados de associação da candidatura/vaga da API ao agente.
- [ ] Ler o PDF original do bucket MinIO usando o object key associado à candidatura.
- [ ] Usar Apache PDFBox para extração, sem LLM.
- [ ] Validar limite de upload de 2 MB no backend.
- [ ] Persistir texto extraído e só então emitir evento ACL para o agente de análise.
- [ ] Tratar PDF inválido, protegido, sem texto ou acima do limite sem iniciar análise/agendamento.

## Agente de análise

- [ ] Receber texto extraído e dados da vaga via mensagem ACL.
- [ ] Normalizar currículo e requisito para minúsculas e remover acentos antes da busca textual.
- [ ] Implementar score por requisito: peso inteiro quando encontrado; zero quando ausente.
- [ ] Implementar score textual como média ponderada: 100 × soma dos pesos encontrados / soma dos pesos válidos.
- [ ] Integrar LangChain4j para obter score LLM entre 0 e 100 comparando currículo com descrição e requisitos.
- [ ] Configurar provedor/credenciais de LLM por variáveis de ambiente; definir modelo e prompts durante a implementação.
- [ ] Gerar embeddings de currículo e de descrição + requisitos com LangChain4j.
- [ ] Calcular `CosineSimilarity` e normalizar o cosseno de [-1,1] para score de [0,100].
- [ ] Calcular e persistir a média aritmética dos três scores.
- [ ] Enviar evento para agendamento somente se score final for estritamente maior que o score mínimo da vaga.
- [ ] Para score menor ou igual ao mínimo, concluir o processo conforme o fluxo de comunicação, sem criar pedido de entrevista.
- [ ] Tratar falhas nos modelos sem aprovar usando scores inválidos.

## Agente de agendamento e agenda

- [ ] Receber via ACL apenas candidaturas encaminhadas pela regra de score.
- [ ] Implementar calendário de segunda a sexta-feira, GMT-3, 08:00–12:00 e 13:30–18:00.
- [ ] Criar slots de uma hora com inícios 08:00, 09:00, 10:00, 11:00, 13:30, 14:30, 15:30 e 16:30.
- [ ] Procurar o primeiro slot disponível cujo início seja posterior à data/hora da aplicação.
- [ ] Verificar número total de entrevistas já agendadas para a vaga antes de criar outra.
- [ ] Contar todas as entrevistas no limite, inclusive as ainda não realizadas.
- [ ] Negar pedido se a contagem for maior ou igual ao máximo da vaga.
- [ ] Tornar atômicas a checagem do limite e a criação da entrevista para evitar excesso sob concorrência.
- [ ] Persistir entrevista com indicador realizada/não realizada e associá-la à candidatura/vaga.
- [ ] Implementar consulta/atualização do indicador de entrevista realizada.
- [ ] Notificar agente de comunicação quando houver entrevista marcada ou negativa por limite.

## Agente de comunicação

- [ ] Manter o agente JADE de comunicação com candidatos.
- [ ] Implementar notificações para não avanço, convite, entrevista marcada e limite de entrevistas atingido.
- [ ] Usar Spring Boot Starter Mail para envio de email.
- [ ] Obter host, porta, usuário, senha e demais opções SMTP por variáveis de ambiente.
- [ ] Registrar mensagens enviadas e erros técnicos no PostgreSQL, sem status persistido adicional.

## Frontend React + Vite

- [ ] Criar frontend independente em React e Vite que consome somente a API Java.
- [ ] Implementar tela principal de Vagas com listagem, cadastro e detalhes.
- [ ] Implementar formulário de vaga com título, descrição, requisitos/pesos, score mínimo, limite de entrevistas e status aberto/fechado.
- [ ] Dentro da vaga, listar candidaturas e permitir enviar nome, email e PDF para aquela vaga.
- [ ] Implementar detalhe da candidatura com dados, texto extraído, scores, status do processo e link para entrevista se existir.
- [ ] Implementar tela Agenda com entrevistas e indicador realizada/não realizada.
- [ ] Atualizar os dados somente no carregamento/refresh da página; não implementar polling ou refresh automático.
- [ ] Manter Vagas e Agenda como únicas telas principais, sem tela própria de logs.
- [ ] Apresentar validações, erros e confirmação de sucesso nos formulários e uploads.

## Integração e validação manual

- [ ] Compilar e executar backend Spring Boot, API e container JADE integrados.
- [ ] Cadastrar várias vagas e verificar persistência e status aberto/fechado.
- [ ] Confirmar que vaga fechada bloqueia envio de currículo pela API.
- [ ] Confirmar que PDFs maiores que 2 MB são rejeitados, PDF válido é armazenado no MinIO e o texto é extraído pelo PDFBox.
- [ ] Confirmar associação exclusiva da candidatura à vaga selecionada.
- [ ] Validar busca textual sem diferença de caixa ou acentos e score ponderado com pesos inteiros de 0 a 100.
- [ ] Validar score LLM, score de embedding normalizado e score final aritmético.
- [ ] Confirmar que score igual ao mínimo não agenda e score maior agenda.
- [ ] Validar escolha do primeiro slot livre após a aplicação, incluindo fim de semana, intervalo e limites do expediente.
- [ ] Confirmar que entrevistas não realizadas contam para o máximo e que o limite não é excedido com pedidos concorrentes.
- [ ] Confirmar que entrevista e indicador realizada/não realizada aparecem na Agenda e no detalhe do processo.
- [ ] Confirmar envio de email usando configuração SMTP de ambiente e registro de mensagens/erros.
- [ ] Confirmar status de candidatura apenas em andamento/concluído e ausência de estados extras persistidos.
- [ ] Recarregar a página e verificar atualização do processo sem polling.
- [ ] Reiniciar a aplicação e confirmar que dados permanecem no PostgreSQL e PDFs continuam acessíveis no MinIO.
