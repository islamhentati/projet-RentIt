package com.rentit.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import org.springframework.context.annotation.Configuration;

/** Swagger UI : bouton « Authorize » pour tester les endpoints protégés avec le token JWT. */
@Configuration
@OpenAPIDefinition(
        info = @Info(title = "RentIt API", version = "1.0",
                description = "Services REST (JSON) de RentIt. Les services SOAP sont publiés sous /ws/*.wsdl"),
        security = @SecurityRequirement(name = "bearerAuth"))
@SecurityScheme(name = "bearerAuth", type = SecuritySchemeType.HTTP, scheme = "bearer", bearerFormat = "JWT")
public class OpenApiConfig {
}
