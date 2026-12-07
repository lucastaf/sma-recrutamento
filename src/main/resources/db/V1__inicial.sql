-- Estado persistente do ambiente do SMA.
-- Datas em UTC, texto ISO-8601.

CREATE TABLE vacancy (
    id          INTEGER PRIMARY KEY AUTOINCREMENT,
    titulo      TEXT NOT NULL,
    descricao   TEXT NOT NULL DEFAULT '',
    requisitos  TEXT NOT NULL,
    criado_em   TEXT NOT NULL
);

CREATE TABLE application (
    id                  INTEGER PRIMARY KEY AUTOINCREMENT,
    vacancy_id          INTEGER NOT NULL REFERENCES vacancy(id),
    arquivo_nome        TEXT NOT NULL,
    arquivo_armazenado  TEXT NOT NULL,
    texto_curriculo     TEXT NOT NULL,
    nome                TEXT,
    email               TEXT,
    telefone            TEXT,
    status              TEXT NOT NULL,
    atualizado_em       TEXT NOT NULL,
    criado_em           TEXT NOT NULL
);
CREATE INDEX idx_application_status ON application(status);

CREATE TABLE analysis (
    application_id        INTEGER PRIMARY KEY REFERENCES application(id),
    nota                  INTEGER NOT NULL,
    recomendacao          TEXT NOT NULL,
    resumo                TEXT NOT NULL,
    requisitos_atendidos  TEXT NOT NULL,
    requisitos_faltantes  TEXT NOT NULL,
    pontos_fortes         TEXT NOT NULL,
    pontos_atencao        TEXT NOT NULL,
    analisador            TEXT NOT NULL,
    modelo                TEXT,
    criado_em             TEXT NOT NULL
);

CREATE TABLE proposal (
    id                INTEGER PRIMARY KEY AUTOINCREMENT,
    application_id    INTEGER NOT NULL REFERENCES application(id),
    token_hash        TEXT NOT NULL UNIQUE,
    status            TEXT NOT NULL,
    slot_escolhido_id INTEGER,
    respondida_em     TEXT,
    expira_em         TEXT NOT NULL,
    criado_em         TEXT NOT NULL
);
CREATE INDEX idx_proposal_status ON proposal(status);

CREATE TABLE proposal_slot (
    id                INTEGER PRIMARY KEY AUTOINCREMENT,
    proposal_id       INTEGER NOT NULL REFERENCES proposal(id),
    entrevistador_id  TEXT NOT NULL,
    inicio            TEXT NOT NULL,
    fim               TEXT NOT NULL,
    recusado          INTEGER NOT NULL DEFAULT 0
);
CREATE INDEX idx_proposal_slot_proposal ON proposal_slot(proposal_id);

CREATE TABLE interview (
    id                INTEGER PRIMARY KEY AUTOINCREMENT,
    application_id    INTEGER NOT NULL REFERENCES application(id),
    proposal_slot_id  INTEGER REFERENCES proposal_slot(id),
    entrevistador_id  TEXT NOT NULL,
    inicio            TEXT NOT NULL,
    fim               TEXT NOT NULL,
    status            TEXT NOT NULL,
    lembrete_enviado  INTEGER NOT NULL DEFAULT 0,
    criado_em         TEXT NOT NULL
);
CREATE INDEX idx_interview_status ON interview(status);

CREATE TABLE message (
    id              INTEGER PRIMARY KEY AUTOINCREMENT,
    application_id  INTEGER NOT NULL REFERENCES application(id),
    direcao         TEXT NOT NULL,
    tipo            TEXT NOT NULL,
    para            TEXT,
    assunto         TEXT NOT NULL,
    corpo           TEXT NOT NULL,
    status          TEXT NOT NULL,
    erro            TEXT,
    criado_em       TEXT NOT NULL
);
CREATE INDEX idx_message_application ON message(application_id);
