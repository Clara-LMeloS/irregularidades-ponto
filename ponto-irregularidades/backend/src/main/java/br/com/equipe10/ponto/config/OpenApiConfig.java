package br.com.equipe10.ponto.config;

import org.springframework.context.annotation.*;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.*;

@Configuration
public class OpenApiConfig {

    @Bean
    OpenAPI api() {

        return new OpenAPI()

                .info(
                        new Info()
                                .title("Detecção de Irregularidades em Registro de Ponto")
                                .description("API de registro de ponto com regras de jornada (CLT), "
                                        + "machine learning e a assistente virtual Clara. "
                                        + "Equipe 10 - #ElasTech (PagBank + SoulCode).")
                                .version("1.0.0")
                )

                .components(
                        new Components()
                                .addSecuritySchemes(
                                        "bearerAuth",
                                        new SecurityScheme()
                                                .type(SecurityScheme.Type.HTTP)
                                                .scheme("bearer")
                                                .bearerFormat("JWT")
                                )
                )

                .addSecurityItem(
                        new SecurityRequirement()
                                .addList("bearerAuth")
                );
    }
}