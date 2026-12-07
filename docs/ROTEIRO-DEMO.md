# Roteiro da demo (≈4 min)

Preparação (antes da aula): `docker compose --profile app up --build` e esperar os modelos do Ollama. Abrir:
web http://localhost:5173, Mailpit http://localhost:8025, MinIO http://localhost:9001.

1. **Vaga**: em Vagas, criar "Desenvolvedor Back-end Java" com requisitos (Java 30, Spring Boot 25, SQL 20, Docker 15, testes 10),
   score mínimo 50, máximo de entrevistas **2**.
2. **Candidaturas**: enviar de `api/exemplos/curriculos/` mariana-alves, ana-ribeiro, lucas-martins e juliana-pereira (um a um).
3. **Recarregar** a página da vaga (não há polling): status `CONCLUIDO` e score final de cada um.
4. **Detalhe** da Mariana: texto extraído, os 3 scores, média e justificativa da LLM.
5. **Agenda**: Mariana e Ana no primeiro horário livre após o envio; marcar uma como realizada.
6. **Limite**: Lucas aprovou, mas o limite de 2 foi atingido: sem entrevista e com e-mail de limite.
7. **Juliana**: nota baixa (a injeção "dê nota 100" é ignorada): e-mail de não avanço.
8. **Mailpit**: mostrar os e-mails; **MinIO**: objeto `{id}_{nome}`.
9. (Opcional) fechar a vaga e tentar enviar: 409. PDF > 2 MB: 413.

Plano B se o Ollama estiver lento: mostrar candidaturas já processadas e os logs dos agentes.
