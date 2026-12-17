package br.org.irede.taskmanagerapi.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
        info = @Info(
                title = "TaskManager API",
                version = "v0.3.0",
                description = "API de tarefas do módulo Java Web — Capacita Brasil / iRede",
                contact = @Contact(name = "Instrutores iRede",
                        url = "https://github.com/irede-java-c2/taskmanager-api")),
        security = @SecurityRequirement(name = "bearerAuth")   // cadeado em todas as rotas
)
@SecurityScheme(
        name = "bearerAuth",            // mesmo nome usado acima
        type = SecuritySchemeType.HTTP,
        scheme = "bearer",
        bearerFormat = "JWT"
)
public class OpenApiConfig {
    
}
