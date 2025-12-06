package com.solar.monitor.web.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * SpringDoc OpenAPI Configuration
 */
@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI api() {
        return new OpenAPI()
                .info(apiInfo());
    }

    private Info apiInfo() {
        return new Info()
                .title("Solar Monitor API")
                .description("API documentation for Solar Panel Monitoring System")
                .version("1.0.0")
                .contact(new Contact()
                        .name("Solar Monitor Team")
                        .url("https://example.com")
                        .email("support@example.com"));
    }
}
