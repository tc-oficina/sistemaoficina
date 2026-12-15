package com.grupo54.autorepairshopsystem.infrastructure.config

import io.swagger.v3.oas.models.OpenAPI
import io.swagger.v3.oas.models.info.Info
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class OpenApiConfig {
    @Bean
    fun openApi(): OpenAPI = OpenAPI().info(
        Info()
            .title("Sistema de Oficina API")
            .version("v1")
            .description("API de gerenciamento de oficina mecânica"),
    )
}
