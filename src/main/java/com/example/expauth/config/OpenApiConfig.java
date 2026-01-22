package com.example.expauth.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * SpringDoc OpenAPI configuration for Swagger UI.
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Authentication/Authorization Framework API")
                        .version("1.0.0")
                        .description("Spring Boot REST API demonstrating custom authentication " +
                                "and authorization using Spring Security and MyBatis Interceptor.\n\n" +
                                "**Authentication**: Set the `X-User-Id` header with one of:\n" +
                                "- `admin-user` (ADMIN role - full access)\n" +
                                "- `owner-user` (OWNER role - Engineering group access)\n" +
                                "- `dev-user` (DEVELOPER role - limited repository access)\n\n" +
                                "**Authorization**:\n" +
                                "- Endpoint-level: Controlled by @PreAuthorize annotations\n" +
                                "- Data-level: Automatically filtered by MyBatis interceptor"))
                .components(new Components()
                        .addSecuritySchemes("X-User-Id", new SecurityScheme()
                                .type(SecurityScheme.Type.APIKEY)
                                .in(SecurityScheme.In.HEADER)
                                .name("X-User-Id")
                                .description("User ID set by API Gateway (use: admin-user, owner-user, or dev-user)")));
    }
}
