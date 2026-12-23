package br.com.agendavet.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    OpenAPI documentacao() {
        return new OpenAPI().info(new Info()
                .title("AgendaVet API")
                .version("v1")
                .description("Gestão de consultas veterinárias. Erros seguem o RFC 9457 (Problem Details)."));
    }
}
