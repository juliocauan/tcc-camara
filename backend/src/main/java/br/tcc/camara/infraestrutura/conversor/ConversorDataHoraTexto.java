package br.tcc.camara.infraestrutura.conversor;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

import java.time.LocalDateTime;

@Converter
public class ConversorDataHoraTexto implements AttributeConverter<LocalDateTime, String> {

    @Override
    public String convertToDatabaseColumn(LocalDateTime valor) {
        return valor == null ? null : valor.toString();
    }

    @Override
    public LocalDateTime convertToEntityAttribute(String valor) {
        return valor == null ? null : LocalDateTime.parse(valor);
    }
}
