package br.tcc.camara.dominio.modelo;

import java.util.Objects;

public record TermoExplicado(String termo, String explicacao) {
    public TermoExplicado {
        Objects.requireNonNull(termo, "termo");
        Objects.requireNonNull(explicacao, "explicacao");
    }
}
