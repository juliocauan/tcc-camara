package br.tcc.camara.aplicacao.dto;

import java.time.LocalDateTime;

public record DetalhesProposicaoDto(
    long id,
    String referencia,
    String ementa,
    String palavrasChave,
    LocalDateTime apresentadaEm,
    String urlInteiroTeor,
    SituacaoDto situacao,
    boolean acompanhada
) {}
