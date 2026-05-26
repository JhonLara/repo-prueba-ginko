package com.ginko.payment.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI paymentPlatformOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("Ginko Payment Platform API")
                        .version("1.0.0")
                        .description("API for provider management and payment orders"));
    }
}
