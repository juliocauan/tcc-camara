package br.tcc.camara.infraestrutura.conversor;

import br.tcc.camara.dominio.modelo.ImpactoArea;
import br.tcc.camara.dominio.modelo.TermoExplicado;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;

import java.util.List;

public abstract class ConversorListaJson<T> implements AttributeConverter<List<T>, String> {

    private static final JsonMapper JSON = JsonMapper.builder().build();

    private final TypeReference<List<T>> tipo;

    ConversorListaJson(TypeReference<List<T>> tipo) {
        this.tipo = tipo;
    }

    @Override
    public String convertToDatabaseColumn(List<T> valor) {
        return JSON.writeValueAsString(valor == null ? List.of() : valor);
    }

    @Override
    public List<T> convertToEntityAttribute(String valor) {
        return valor == null ? List.of() : JSON.readValue(valor, tipo);
    }

    @Converter
    public static class Impactos extends ConversorListaJson<ImpactoArea> {
        public Impactos() {
            super(new TypeReference<>() {
            });
        }
    }

    @Converter
    public static class Termos extends ConversorListaJson<TermoExplicado> {
        public Termos() {
            super(new TypeReference<>() {
            });
        }
    }
}
