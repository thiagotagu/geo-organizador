package com.diginews.geo_organizador.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.context.annotation.Configuration;

@OpenAPIDefinition(
        info = @Info(
                title = "Route Planner API",
                version = "1.0.0",
                description = "API para ordenar destinos por proximidade (Haversine + 2-opt).",
                contact = @Contact(name = "Thiago Rodrigues")
        )
)
@Configuration
public class OpenApiConfig {}

