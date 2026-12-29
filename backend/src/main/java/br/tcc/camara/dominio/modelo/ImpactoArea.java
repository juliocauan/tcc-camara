package br.tcc.camara.dominio.modelo;

import java.util.Objects;

public record ImpactoArea(String area, String descricao, Certeza certeza) {
    public ImpactoArea {
        Objects.requireNonNull(area, "area");
        Objects.requireNonNull(descricao, "descricao");
        Objects.requireNonNull(certeza, "certeza");
    }
}
