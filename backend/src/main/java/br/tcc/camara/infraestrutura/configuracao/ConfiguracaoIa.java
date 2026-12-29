package br.tcc.camara.infraestrutura.configuracao;

import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.openai.OpenAiChatModel;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
@EnableConfigurationProperties(PropriedadesIa.class)
public class ConfiguracaoIa {

    @Bean
    ChatModel modeloLinguagem(PropriedadesIa ia) {
        return OpenAiChatModel.builder()
                .baseUrl(ia.urlBase())
                .apiKey(ia.chave())
                .modelName(ia.modelo())
                .temperature(ia.temperatura())
                .timeout(ia.tempoLimite())
                .maxRetries(0)
                .logRequests(ia.registrarRequisicoes())
                .logResponses(ia.registrarRequisicoes())
                .build();
    }
}
