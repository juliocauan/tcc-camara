package br.tcc.camara.dominio.modelo;

import br.tcc.camara.infraestrutura.conversor.ConversorDataHoraTexto;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Embeddable;

import java.time.LocalDateTime;
import java.util.Objects;

@Embeddable
public record SituacaoProposicao(
    @Column(name = "situacao_descricao")
    String descricao,
    @Column(name = "situacao_sigla_orgao")
    String siglaOrgao,
    @Column(name = "situacao_atualizada_em")
    @Convert(converter = ConversorDataHoraTexto.class)
    LocalDateTime atualizadaEm,
    @Column(name = "situacao_descricao_tramitacao")
    String descricaoTramitacao,
    @Column(name = "situacao_despacho")
    String despacho
) {

    public SituacaoProposicao {
        Objects.requireNonNull(atualizadaEm, "atualizadaEm");
    }
}
