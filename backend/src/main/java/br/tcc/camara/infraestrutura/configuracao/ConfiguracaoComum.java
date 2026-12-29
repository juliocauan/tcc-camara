package br.tcc.camara.infraestrutura.configuracao;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.sqlite.SQLiteConfig;
import org.sqlite.SQLiteDataSource;

import javax.sql.DataSource;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;

@Configuration(proxyBeanMethods = false)
@EnableConfigurationProperties(PropriedadesBanco.class)
public class ConfiguracaoComum {

    @Bean
    Clock relogio() {
        return Clock.systemUTC();
    }

    @Bean
    DataSource bancoDeDados(PropriedadesBanco propriedades) {
        Path caminho = propriedades.caminho().toAbsolutePath();
        try {
            Files.createDirectories(caminho.getParent());
        } catch (IOException falha) {
            throw new UncheckedIOException("Não foi possível criar a pasta do banco " + caminho.getParent(), falha);
        }
        SQLiteConfig configuracao = new SQLiteConfig();
        configuracao.setJournalMode(SQLiteConfig.JournalMode.WAL);
        configuracao.enforceForeignKeys(true);
        configuracao.setBusyTimeout(5_000);
        SQLiteDataSource bancoDeDados = new SQLiteDataSource(configuracao);
        bancoDeDados.setUrl("jdbc:sqlite:" + caminho);
        return bancoDeDados;
    }
}
