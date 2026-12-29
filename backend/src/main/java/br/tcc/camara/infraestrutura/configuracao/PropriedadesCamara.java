package br.tcc.camara.infraestrutura.configuracao;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

@ConfigurationProperties("app.camara")
public record PropriedadesCamara(String urlBase, Duration tempoLimite) {}
