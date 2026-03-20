package br.com.horacio.coopvote.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuração do OpenAPI / Swagger.
 *
 * Desenvolvido por Horacio Barros.
 *
 * @author Horacio Barros
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI().info(new Info()
                .title("CoopVote API - Horacio Barros")
                .description("API REST para gerenciamento de pautas, sessões e votos em contexto cooperativista.")
                .version("v1")
                .contact(new Contact()
                        .name("Horacio Barros")
                        ));
    }
}
