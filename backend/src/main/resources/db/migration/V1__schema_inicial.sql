-- Necessária para combinar igualdade (id) e sobreposição (período) nas restrições de exclusão.
CREATE EXTENSION IF NOT EXISTS btree_gist;

CREATE TABLE tutor (
    id        BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    nome      VARCHAR(120) NOT NULL,
    email     VARCHAR(160) NOT NULL,
    telefone  VARCHAR(20)  NOT NULL,
    criado_em TIMESTAMPTZ  NOT NULL DEFAULT now()
);
CREATE UNIQUE INDEX uk_tutor_email ON tutor (lower(email));

CREATE TABLE animal (
    id              BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    tutor_id        BIGINT      NOT NULL REFERENCES tutor (id),
    nome            VARCHAR(80) NOT NULL,
    especie         VARCHAR(40) NOT NULL,
    raca            VARCHAR(80),
    data_nascimento DATE,
    criado_em       TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX ix_animal_tutor ON animal (tutor_id);

CREATE TABLE especialidade (
    id   BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    nome VARCHAR(80) NOT NULL
);
CREATE UNIQUE INDEX uk_especialidade_nome ON especialidade (lower(nome));

CREATE TABLE veterinario (
    id        BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    nome      VARCHAR(120) NOT NULL,
    crmv      VARCHAR(20)  NOT NULL,
    criado_em TIMESTAMPTZ  NOT NULL DEFAULT now()
);
CREATE UNIQUE INDEX uk_veterinario_crmv ON veterinario (upper(crmv));

CREATE TABLE veterinario_especialidade (
    veterinario_id   BIGINT NOT NULL REFERENCES veterinario (id),
    especialidade_id BIGINT NOT NULL REFERENCES especialidade (id),
    PRIMARY KEY (veterinario_id, especialidade_id)
);

CREATE TABLE consulta (
    id                  BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    animal_id           BIGINT       NOT NULL REFERENCES animal (id),
    veterinario_id      BIGINT       NOT NULL REFERENCES veterinario (id),
    inicio              TIMESTAMPTZ  NOT NULL,
    fim                 TIMESTAMPTZ  NOT NULL,
    status              VARCHAR(20)  NOT NULL DEFAULT 'AGENDADA',
    motivo              VARCHAR(255) NOT NULL,
    anotacoes           VARCHAR(2000),
    motivo_cancelamento VARCHAR(255),
    versao              BIGINT       NOT NULL DEFAULT 0,
    criado_em           TIMESTAMPTZ  NOT NULL DEFAULT now(),
    CONSTRAINT ck_consulta_periodo CHECK (fim > inicio),
    CONSTRAINT ck_consulta_status CHECK (
        status IN ('AGENDADA', 'CONFIRMADA', 'EM_ATENDIMENTO', 'FINALIZADA', 'CANCELADA')),
    -- Garantem a agenda mesmo com requisições concorrentes. Intervalo [inicio, fim):
    -- uma consulta pode começar exatamente quando a anterior termina.
    CONSTRAINT ex_consulta_veterinario EXCLUDE USING gist (
        veterinario_id WITH =, tstzrange(inicio, fim) WITH &&) WHERE (status <> 'CANCELADA'),
    CONSTRAINT ex_consulta_animal EXCLUDE USING gist (
        animal_id WITH =, tstzrange(inicio, fim) WITH &&) WHERE (status <> 'CANCELADA')
);
CREATE INDEX ix_consulta_inicio ON consulta (inicio);
CREATE INDEX ix_consulta_status ON consulta (status);
