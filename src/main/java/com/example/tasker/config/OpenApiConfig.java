package com.example.tasker.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.*;
import org.springdoc.core.utils.SpringDocUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {
    @Value("${app.keycloak.auth-server-url.external}")
    private String authUrl;

    static {
        SpringDocUtils.getConfig().replaceWithClass(com.example.tasker.model.auth.User.class, Void.class);
        SpringDocUtils.getConfig().replaceWithClass(com.example.tasker.auth.MessageResponse.class, Void.class);
    }

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info().title("Task Manager API").version("1.0"))
                .addSecurityItem(new SecurityRequirement()
                        .addList("bearerAuth")
                        .addList("keycloakAuth")
                )
                .components(new Components()
                        .addSecuritySchemes("bearerAuth", new SecurityScheme()
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT"))
                        .addSecuritySchemes("keycloakAuth", new SecurityScheme()
                                .type(SecurityScheme.Type.OAUTH2)
                                .description("Keycloak OAuth2 Authentication")
                                .flows(new OAuthFlows()
                                        .password(new OAuthFlow()
                                                .tokenUrl(authUrl)
                                                .scopes(new Scopes()
                                                        .addString("openid", "OpenID Connect scope")))
                                )
                        ));
    }
}
