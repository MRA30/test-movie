package com.mra.exercise.testmovie.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.servers.Server;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
    info = @Info(
        title = "Movie Collection API",
        version = "1.0",
        description = "CRUD API for managing movies and genre master data.",
        contact = @Contact(name = "Movie App")
    ),
    servers = @Server(url = "/", description = "Default server")
)
public class OpenApiConfig {
}

