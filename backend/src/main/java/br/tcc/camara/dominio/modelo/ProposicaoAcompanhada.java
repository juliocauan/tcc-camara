package br.tcc.camara.dominio.modelo;

import br.tcc.camara.infraestrutura.conversor.ConversorInstanteTexto;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.MapsId;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.Objects;

@Entity
@Table(name = "proposicao_acompanhada")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ProposicaoAcompanhada {

    @Id
    private Long idProposicao;
    @MapsId
    @OneToOne(optional = false)
    @JoinColumn(name = "id_proposicao")
    private Proposicao proposicao;
    @Convert(converter = ConversorInstanteTexto.class)
    private Instant acompanhadaDesde;

    public ProposicaoAcompanhada(Proposicao proposicao, Instant acompanhadaDesde) {
        this.proposicao = Objects.requireNonNull(proposicao, "proposicao");
        this.acompanhadaDesde = Objects.requireNonNull(acompanhadaDesde, "acompanhadaDesde");
    }
}
