package br.tcc.camara.aplicacao.dto;

import java.time.LocalDateTime;

public record ItemProposicaoDto(
    long id,
    String referencia,
    String ementa,
    LocalDateTime apresentadaEm
) {}
