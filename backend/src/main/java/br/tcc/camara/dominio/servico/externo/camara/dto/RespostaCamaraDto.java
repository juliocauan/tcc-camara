package br.tcc.camara.dominio.servico.externo.camara.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record RespostaCamaraDto<T>(T dados) {}
