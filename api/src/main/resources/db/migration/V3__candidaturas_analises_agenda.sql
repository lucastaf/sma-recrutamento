-- Candidaturas com e-mail e status do processo (somente EM_ANDAMENTO / CONCLUIDO).
ALTER TABLE candidates ADD COLUMN IF NOT EXISTS email VARCHAR(255) NOT NULL DEFAULT '';
ALTER TABLE candidates ALTER COLUMN email DROP DEFAULT;
ALTER TABLE candidates ADD COLUMN IF NOT EXISTS status VARCHAR(20) NOT NULL DEFAULT 'EM_ANDAMENTO';
ALTER TABLE candidates
    ADD CONSTRAINT chk_candidates_status CHECK (status IN ('EM_ANDAMENTO', 'CONCLUIDO'));
CREATE INDEX IF NOT EXISTS idx_candidates_opening ON candidates (opening_id);

-- Resultado da análise: existir a linha significa que a análise foi feita (sem status).
CREATE TABLE IF NOT EXISTS analyses (
    candidate_id INTEGER PRIMARY KEY REFERENCES candidates (id),
    textual_score NUMERIC(5, 2) NOT NULL CHECK (textual_score BETWEEN 0 AND 100),
    llm_score NUMERIC(5, 2) NOT NULL CHECK (llm_score BETWEEN 0 AND 100),
    embedding_score NUMERIC(5, 2) NOT NULL CHECK (embedding_score BETWEEN 0 AND 100),
    final_score NUMERIC(5, 2) NOT NULL CHECK (final_score BETWEEN 0 AND 100),
    llm_justification TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT now()
);

-- Agenda única: um slot de horário comporta uma única entrevista.
ALTER TABLE schedules
    ADD CONSTRAINT uq_schedules_time UNIQUE (schedule_time);
ALTER TABLE schedules
    ADD CONSTRAINT uq_schedules_candidate UNIQUE (candidate_id);
CREATE INDEX IF NOT EXISTS idx_schedules_opening ON schedules (opening_id);

-- Registro das mensagens enviadas; erro técnico preenchido apenas quando o envio falha.
ALTER TABLE notifications_sended ADD COLUMN IF NOT EXISTS recipient VARCHAR(255);
ALTER TABLE notifications_sended ADD COLUMN IF NOT EXISTS subject VARCHAR(255);
ALTER TABLE notifications_sended ADD COLUMN IF NOT EXISTS error TEXT;
