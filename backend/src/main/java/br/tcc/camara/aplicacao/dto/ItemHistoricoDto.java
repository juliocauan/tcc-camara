package br.tcc.camara.aplicacao.dto;

import java.time.Instant;

public record ItemHistoricoDto(
    ItemProposicaoDto proposicao,
    Instant consultadaEm
) {}
