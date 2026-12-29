package br.tcc.camara.aplicacao.dto;

import java.time.Instant;

public record ItemAcompanhadaDto(
    ItemProposicaoDto proposicao,
    Instant acompanhadaDesde
) {}
