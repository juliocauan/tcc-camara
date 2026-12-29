package br.tcc.camara.dominio.modelo;

import java.util.List;
import java.util.Optional;

public record CriteriosBusca(
    TipoProposicao tipo,
    Integer numero,
    Integer ano,
    String palavrasChave,
    int pagina
) {

    public static final int ITENS_POR_PAGINA = 20;

    public CriteriosBusca {
        if (pagina < 1) {
            throw new IllegalArgumentException("A página começa em 1");
        }
        palavrasChave = palavrasChave == null || palavrasChave.isBlank() ? null : palavrasChave.strip();
    }

    public static CriteriosBusca de(String siglaTipo, Integer numero, Integer ano, String palavrasChave, int pagina) {
        TipoProposicao tipo = siglaTipo == null || siglaTipo.isBlank() ? null : TipoProposicao.de(siglaTipo);
        return new CriteriosBusca(tipo, numero, ano, palavrasChave, pagina);
    }

    public List<TipoProposicao> tiposBuscados() {
        return tipo == null ? List.of(TipoProposicao.values()) : List.of(tipo);
    }

    public Optional<Integer> filtroNumero() {
        return Optional.ofNullable(numero);
    }

    public Optional<Integer> filtroAno() {
        return Optional.ofNullable(ano);
    }

    public Optional<String> filtroPalavrasChave() {
        return Optional.ofNullable(palavrasChave);
    }

    public int itensPorPagina() {
        return ITENS_POR_PAGINA;
    }

    public int deslocamento() {
        return (pagina - 1) * ITENS_POR_PAGINA;
    }
}
