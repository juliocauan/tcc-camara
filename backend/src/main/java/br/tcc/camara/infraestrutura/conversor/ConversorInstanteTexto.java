package br.tcc.camara.infraestrutura.conversor;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

import java.time.Instant;

@Converter
public class ConversorInstanteTexto implements AttributeConverter<Instant, String> {

    @Override
    public String convertToDatabaseColumn(Instant valor) {
        return valor == null ? null : valor.toString();
    }

    @Override
    public Instant convertToEntityAttribute(String valor) {
        return valor == null ? null : Instant.parse(valor);
    }
}
