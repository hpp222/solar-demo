package com.solar.monitor.web.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import springfox.documentation.builders.ApiInfoBuilder;
import springfox.documentation.builders.PathSelectors;
import springfox.documentation.builders.RequestHandlerSelectors;
import springfox.documentation.service.ApiInfo;
import springfox.documentation.service.Contact;
import springfox.documentation.spi.DocumentationType;
import springfox.documentation.spring.web.plugins.Docket;
import springfox.documentation.swagger2.annotations.EnableSwagger2;

/**
 * Swagger 2 Configuration
 * MAJOR UPGRADE ISSUE:
 * - Springfox Swagger 2 is deprecated and not compatible with Spring Boot 3.x
 * - Need to migrate to springdoc-openapi (OpenAPI 3.0)
 * - @EnableSwagger2 annotation removed in newer versions
 * - Docket configuration API changed
 */
@Configuration
@EnableSwagger2
public class SwaggerConfig {

    @Bean
    public Docket api() {
        return new Docket(DocumentationType.SWAGGER_2)
                .apiInfo(apiInfo())
                .select()
                .apis(RequestHandlerSelectors.basePackage("com.solar.monitor.web.controller"))
                .paths(PathSelectors.any())
                .build();
    }

    private ApiInfo apiInfo() {
        return new ApiInfoBuilder()
                .title("Solar Monitor API")
                .description("API documentation for Solar Panel Monitoring System")
                .version("1.0.0")
                .contact(new Contact("Solar Monitor Team", "https://example.com", "support@example.com"))
                .build();
    }
}