package br.tcc.camara.dominio.servico.externo.camara.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record ProposicaoCamaraDto(
    long id,
    String siglaTipo,
    int numero,
    int ano,
    String ementa,
    String ementaDetalhada,
    String keywords,
    String dataApresentacao,
    String urlInteiroTeor,
    StatusCamaraDto statusProposicao
) {

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record StatusCamaraDto(
        String dataHora,
        String siglaOrgao,
        String descricaoTramitacao,
        String descricaoSituacao,
        String despacho
    ) {}
}
