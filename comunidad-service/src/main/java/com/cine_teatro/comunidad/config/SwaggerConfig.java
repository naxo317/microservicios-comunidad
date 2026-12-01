package com.cine_teatro.comunidad.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI comunidadOpenAPI() {

        return new OpenAPI()
                .info(new Info()
                        .title("Cine & Teatro - Comunidad API")
                        .description("Microservicio encargado de gestionar "
                                + "publicaciones, comentarios, likes, "
                                + "republicaciones y reportes.")
                        .version("1.0.0"))
                .components(new Components()
                        .addSecuritySchemes("bearerAuth",
                                new SecurityScheme()
                                        .type(SecurityScheme.Type.HTTP)
                                        .scheme("bearer")
                                        .bearerFormat("JWT")));
    }
}