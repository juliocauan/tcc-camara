package br.tcc.camara.infraestrutura.configuracao;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.nio.file.Path;

@ConfigurationProperties("app.banco")
public record PropriedadesBanco(Path caminho) {}
