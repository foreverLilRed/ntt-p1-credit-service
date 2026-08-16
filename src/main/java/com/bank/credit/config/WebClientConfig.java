package com.bank.credit.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;

/**
 * WebClient beans used for inter-service communication.
 */
@Configuration
public class WebClientConfig {

    @Bean
    public WebClient customerWebClient(CustomerServiceProperties properties) {
        return WebClient.builder()
                .baseUrl(properties.getBaseUrl())
                .build();
    }
}
