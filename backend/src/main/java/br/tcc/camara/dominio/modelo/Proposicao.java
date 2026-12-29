package br.tcc.camara.dominio.modelo;

import br.tcc.camara.infraestrutura.conversor.ConversorDataHoraTexto;
import jakarta.persistence.Convert;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Objects;

@Entity
@Table(name = "proposicao")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Proposicao {

    private static final int PRIMEIRO_ANO = 1946;

    @Id
    private Long id;
    @Enumerated(EnumType.STRING)
    private TipoProposicao tipo;
    private int numero;
    private int ano;
    private String ementa;
    private String ementaDetalhada;
    private String palavrasChave;
    @Convert(converter = ConversorDataHoraTexto.class)
    private LocalDateTime apresentadaEm;
    private String urlInteiroTeor;
    @Embedded
    private SituacaoProposicao situacao;

    public Proposicao(Long id, TipoProposicao tipo, int numero, int ano, String ementa, String ementaDetalhada,
                      String palavrasChave, LocalDateTime apresentadaEm, String urlInteiroTeor,
                      SituacaoProposicao situacao) {
        if (numero < 0) {
            throw new IllegalArgumentException("O número não pode ser negativo");
        }
        if (ano < PRIMEIRO_ANO) {
            throw new IllegalArgumentException("Ano fora do intervalo: " + ano);
        }
        this.id = Objects.requireNonNull(id, "id");
        this.tipo = Objects.requireNonNull(tipo, "tipo");
        this.numero = numero;
        this.ano = ano;
        this.ementa = Objects.requireNonNull(ementa, "ementa");
        this.ementaDetalhada = ementaDetalhada == null ? "" : ementaDetalhada.strip();
        this.palavrasChave = palavrasChave == null ? "" : palavrasChave.strip();
        this.apresentadaEm = apresentadaEm;
        this.urlInteiroTeor = urlInteiroTeor;
        this.situacao = situacao;
    }

    public void atualizarCom(Proposicao recente) {
        tipo = recente.tipo;
        numero = recente.numero;
        ano = recente.ano;
        ementa = recente.ementa;
        ementaDetalhada = recente.ementaDetalhada;
        palavrasChave = recente.palavrasChave;
        apresentadaEm = recente.apresentadaEm;
        if (recente.urlInteiroTeor != null) {
            urlInteiroTeor = recente.urlInteiroTeor;
        }
        if (recente.situacao != null) {
            situacao = recente.situacao;
        }
    }

    public String getReferencia() {
        return "%s %d/%d".formatted(tipo.name(), numero, ano);
    }
}
