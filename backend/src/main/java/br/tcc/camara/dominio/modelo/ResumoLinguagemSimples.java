package br.tcc.camara.dominio.modelo;

import br.tcc.camara.infraestrutura.conversor.ConversorListaJson;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Objects;

@Entity
@Table(name = "resumo")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ResumoLinguagemSimples {

    @Id
    private Long idProposicao;
    private String resumoSimples;
    private String oQueMuda;
    @Column(name = "quem_e_afetado")
    private String quemEAfetado;
    private String comoSeraAplicada;
    @Column(name = "impactos_json")
    @Convert(converter = ConversorListaJson.Impactos.class)
    private List<ImpactoArea> impactos;
    @Column(name = "termos_explicados_json")
    @Convert(converter = ConversorListaJson.Termos.class)
    private List<TermoExplicado> termosExplicados;

    public ResumoLinguagemSimples(Long idProposicao, String resumoSimples, String oQueMuda, String quemEAfetado,
                                  String comoSeraAplicada, List<ImpactoArea> impactos,
                                  List<TermoExplicado> termosExplicados) {
        if (resumoSimples == null || resumoSimples.isBlank()) {
            throw new IllegalArgumentException("O resumo simples não pode ser vazio");
        }
        this.idProposicao = Objects.requireNonNull(idProposicao, "idProposicao");
        this.resumoSimples = resumoSimples;
        this.oQueMuda = Objects.requireNonNullElse(oQueMuda, "");
        this.quemEAfetado = Objects.requireNonNullElse(quemEAfetado, "");
        this.comoSeraAplicada = Objects.requireNonNullElse(comoSeraAplicada, "");
        this.impactos = impactos == null ? List.of() : List.copyOf(impactos);
        this.termosExplicados = termosExplicados == null ? List.of() : List.copyOf(termosExplicados);
    }
}
