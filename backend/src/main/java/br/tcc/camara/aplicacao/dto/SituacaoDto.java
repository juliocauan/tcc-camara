package br.tcc.camara.aplicacao.dto;

import java.time.LocalDateTime;

public record SituacaoDto(
    String descricao,
    String siglaOrgao,
    LocalDateTime atualizadaEm,
    String descricaoTramitacao,
    String despacho
) {}
