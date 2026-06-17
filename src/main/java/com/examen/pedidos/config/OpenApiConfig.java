package com.examen.pedidos.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI pedidosOpenAPI() {
        return new OpenAPI().info(new Info()
                .title("API REST de Gestion de Pedidos")
                .version("1.0.0")
                .description("Examen Modulo 4 - Spring Boot 3, JPA, SOLID, Builder y manejo de excepciones."));
    }
}
