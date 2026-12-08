package br.com.ifba.academia.infrastructure.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;

@Configuration
public class ConfiguracaoWebClient {
    @Bean
    public WebClient viaCepWebClient(@Value("${aerogym.integracao.viacep.base-url}") String urlBase) {
        return WebClient.builder().baseUrl(urlBase).build();
    }
}
