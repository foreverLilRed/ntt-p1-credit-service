package com.bank.credit.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * OpenAPI documentation configuration for the credit service.
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI creditOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("Credit Service API")
                        .description("Active products: personal/business credits and credit cards")
                        .version("1.0.0"));
    }
}
