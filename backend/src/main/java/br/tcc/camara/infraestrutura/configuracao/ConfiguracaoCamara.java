package br.tcc.camara.infraestrutura.configuracao;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

import java.net.http.HttpClient;

@Configuration(proxyBeanMethods = false)
@EnableConfigurationProperties(PropriedadesCamara.class)
public class ConfiguracaoCamara {

    @Bean
    RestClient clienteCamara(PropriedadesCamara camara) {
        HttpClient clienteHttp = HttpClient.newBuilder()
                .connectTimeout(camara.tempoLimite())
                .followRedirects(HttpClient.Redirect.NORMAL)
                .build();
        JdkClientHttpRequestFactory fabrica = new JdkClientHttpRequestFactory(clienteHttp);
        fabrica.setReadTimeout(camara.tempoLimite());
        return RestClient.builder()
                .baseUrl(camara.urlBase())
                .requestFactory(fabrica)
                .defaultHeader("User-Agent", "tcc-camara/1.0")
                .build();
    }
}
