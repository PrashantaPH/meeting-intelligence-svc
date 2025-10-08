package com.intelligence.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.reactive.ReactorClientHttpConnector;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.netty.http.client.HttpClient;

@Configuration
public class AppConfig {

    @Bean
    public WebClient webClient() {
        SslContextFactory.disableSslValidation(); // Custom method below

        HttpClient httpClient = HttpClient.create().secure(sslContextSpec -> {
            sslContextSpec.sslContext(SslContextFactory.getInsecureSslContext());
        });

        return WebClient.builder()
                .clientConnector(new ReactorClientHttpConnector(httpClient))
                .build();
    }
}
