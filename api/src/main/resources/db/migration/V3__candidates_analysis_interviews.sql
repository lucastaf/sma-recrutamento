-- Alinha o schema aos contratos de docs.md: candidatura com email/status,
-- análise com os três scores, entrevistas e log de emails.
-- Datas passam a TIMESTAMPTZ; a aplicação apresenta tudo em GMT-3.

-- Vagas -----------------------------------------------------------------------
ALTER TABLE openings RENAME COLUMN max_schedules TO max_interviews;
ALTER TABLE openings
    ALTER COLUMN created_at TYPE TIMESTAMPTZ USING created_at AT TIME ZONE 'America/Sao_Paulo';
ALTER TABLE openings
    ADD CONSTRAINT chk_openings_min_score CHECK (min_score BETWEEN 0 AND 100),
    ADD CONSTRAINT chk_openings_max_interviews CHECK (max_interviews >= 1);

-- Candidaturas ----------------------------------------------------------------
ALTER TABLE candidates ADD COLUMN email VARCHAR(255);
UPDATE candidates SET email = 'desconhecido@invalid' WHERE email IS NULL;
ALTER TABLE candidates ALTER COLUMN email SET NOT NULL;

ALTER TABLE candidates
    ADD COLUMN status VARCHAR(20) NOT NULL DEFAULT 'EM_ANDAMENTO',
    ADD CONSTRAINT chk_candidates_status CHECK (status IN ('EM_ANDAMENTO', 'CONCLUIDO'));

-- A candidatura é criada antes do upload para obter o id usado no nome do objeto.
ALTER TABLE candidates ALTER COLUMN curriculum_path DROP NOT NULL;
ALTER TABLE candidates
    ALTER COLUMN applied_at TYPE TIMESTAMPTZ USING applied_at AT TIME ZONE 'America/Sao_Paulo';

CREATE INDEX IF NOT EXISTS idx_candidates_opening ON candidates (opening_id);

-- Análises --------------------------------------------------------------------
CREATE TABLE candidate_analyses (
    candidate_id       INTEGER PRIMARY KEY REFERENCES candidates (id),
    text_score         NUMERIC(5, 2) NOT NULL CHECK (text_score BETWEEN 0 AND 100),
    llm_score          NUMERIC(5, 2) NOT NULL CHECK (llm_score BETWEEN 0 AND 100),
    embedding_score    NUMERIC(5, 2) NOT NULL CHECK (embedding_score BETWEEN 0 AND 100),
    final_score        NUMERIC(5, 2) NOT NULL CHECK (final_score BETWEEN 0 AND 100),
    min_score          INTEGER NOT NULL,
    llm_rationale      TEXT,
    matched_requisites TEXT[] NOT NULL DEFAULT '{}',
    analyzed_at        TIMESTAMPTZ NOT NULL DEFAULT now()
);

-- Entrevistas -----------------------------------------------------------------
ALTER TABLE schedules RENAME TO interviews;
ALTER TABLE interviews RENAME COLUMN schedule_time TO scheduled_at;
ALTER TABLE interviews
    ALTER COLUMN scheduled_at TYPE TIMESTAMPTZ USING scheduled_at AT TIME ZONE 'America/Sao_Paulo',
    ALTER COLUMN created_at TYPE TIMESTAMPTZ USING created_at AT TIME ZONE 'America/Sao_Paulo';
-- Uma entrevista por candidatura e um único entrevistador: um slot por horário.
ALTER TABLE interviews
    ADD CONSTRAINT uq_interviews_candidate UNIQUE (candidate_id),
    ADD CONSTRAINT uq_interviews_scheduled_at UNIQUE (scheduled_at);
CREATE INDEX IF NOT EXISTS idx_interviews_opening ON interviews (opening_id);

-- Emails enviados -------------------------------------------------------------
ALTER TABLE notifications_sended RENAME TO notifications;
ALTER TABLE notifications RENAME COLUMN created_at TO sent_at;
ALTER TABLE notifications
    ALTER COLUMN sent_at TYPE TIMESTAMPTZ USING sent_at AT TIME ZONE 'America/Sao_Paulo';
ALTER TABLE notifications
    ADD COLUMN type      VARCHAR(40),
    ADD COLUMN recipient VARCHAR(255),
    ADD COLUMN subject   VARCHAR(255),
    ADD COLUMN error     TEXT;
UPDATE notifications SET type = 'LEGACY', recipient = '', subject = '' WHERE type IS NULL;
ALTER TABLE notifications
    ALTER COLUMN type SET NOT NULL,
    ALTER COLUMN recipient SET NOT NULL,
    ALTER COLUMN subject SET NOT NULL;
CREATE INDEX IF NOT EXISTS idx_notifications_candidate ON notifications (candidate_id);
