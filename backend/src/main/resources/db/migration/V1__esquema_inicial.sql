CREATE TABLE IF NOT EXISTS proposicao (
    id                            INTEGER PRIMARY KEY,
    tipo                          TEXT    NOT NULL,
    numero                        INTEGER NOT NULL,
    ano                           INTEGER NOT NULL,
    ementa                        TEXT    NOT NULL,
    ementa_detalhada              TEXT    NOT NULL DEFAULT '',
    palavras_chave                TEXT    NOT NULL DEFAULT '',
    apresentada_em                TEXT,
    url_inteiro_teor              TEXT,
    situacao_descricao            TEXT,
    situacao_sigla_orgao          TEXT,
    situacao_atualizada_em        TEXT,
    situacao_descricao_tramitacao TEXT,
    situacao_despacho             TEXT
);

CREATE INDEX IF NOT EXISTS idx_proposicao_tipo_ano ON proposicao (tipo, ano);

CREATE VIRTUAL TABLE IF NOT EXISTS proposicao_fts USING fts5(
    ementa,
    palavras_chave,
    content = 'proposicao',
    content_rowid = 'id',
    tokenize = 'unicode61 remove_diacritics 2'
);

CREATE TRIGGER IF NOT EXISTS proposicao_fts_apos_insercao AFTER INSERT ON proposicao BEGIN
    INSERT INTO proposicao_fts (rowid, ementa, palavras_chave) VALUES (new.id, new.ementa, new.palavras_chave);
END;

CREATE TRIGGER IF NOT EXISTS proposicao_fts_apos_exclusao AFTER DELETE ON proposicao BEGIN
    INSERT INTO proposicao_fts (proposicao_fts, rowid, ementa, palavras_chave)
    VALUES ('delete', old.id, old.ementa, old.palavras_chave);
END;

CREATE TRIGGER IF NOT EXISTS proposicao_fts_apos_atualizacao AFTER UPDATE ON proposicao BEGIN
    INSERT INTO proposicao_fts (proposicao_fts, rowid, ementa, palavras_chave)
    VALUES ('delete', old.id, old.ementa, old.palavras_chave);
    INSERT INTO proposicao_fts (rowid, ementa, palavras_chave) VALUES (new.id, new.ementa, new.palavras_chave);
END;

CREATE TABLE IF NOT EXISTS resumo (
    id_proposicao          INTEGER PRIMARY KEY REFERENCES proposicao (id),
    resumo_simples         TEXT    NOT NULL,
    o_que_muda             TEXT    NOT NULL,
    quem_e_afetado         TEXT    NOT NULL,
    impactos_json          TEXT    NOT NULL,
    termos_explicados_json TEXT    NOT NULL
);
