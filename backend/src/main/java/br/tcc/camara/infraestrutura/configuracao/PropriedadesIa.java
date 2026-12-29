package br.tcc.camara.infraestrutura.configuracao;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

@ConfigurationProperties("app.ia")
public record PropriedadesIa(
    String urlBase,
    String chave,
    String modelo,
    Double temperatura,
    int contextoMaximo,
    Duration tempoLimite,
    boolean registrarRequisicoes
) {}
