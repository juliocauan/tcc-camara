CREATE TABLE proposicao_acompanhada (
    id_proposicao     INTEGER PRIMARY KEY REFERENCES proposicao (id),
    acompanhada_desde TEXT    NOT NULL
);

CREATE TABLE consulta_proposicao (
    id_proposicao INTEGER PRIMARY KEY REFERENCES proposicao (id),
    consultada_em TEXT    NOT NULL
);

CREATE INDEX idx_consulta_proposicao_consultada_em ON consulta_proposicao (consultada_em);
