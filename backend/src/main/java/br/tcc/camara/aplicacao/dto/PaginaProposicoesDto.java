package br.tcc.camara.aplicacao.dto;

import java.util.List;

public record PaginaProposicoesDto(
    List<ItemProposicaoDto> itens,
    int pagina
) {}
