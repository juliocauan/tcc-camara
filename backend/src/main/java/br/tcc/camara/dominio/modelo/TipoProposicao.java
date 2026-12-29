package br.tcc.camara.dominio.modelo;

import java.util.Arrays;
import java.util.Locale;

public enum TipoProposicao {
    PL,
    PEC;

    public static TipoProposicao de(String sigla) {
        String siglaNormalizada = sigla == null ? "" : sigla.strip().toUpperCase(Locale.ROOT);
        return Arrays.stream(values())
            .filter(tipo -> tipo.name().equals(siglaNormalizada))
            .findFirst()
            .orElseThrow(() -> new IllegalArgumentException("Só acompanhamos PL e PEC: " + sigla));
    }

    public static boolean ehAcompanhado(String sigla) {
        return sigla != null && Arrays.stream(values()).anyMatch(tipo -> tipo.name().equalsIgnoreCase(sigla.strip()));
    }
}
