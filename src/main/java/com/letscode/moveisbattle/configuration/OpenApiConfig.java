package com.letscode.moveisbattle.configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuração da documentação da API.
 * 
 * Esta classe configura o Swagger/OpenAPI, que gera automaticamente uma
 * documentação interativa da nossa API. Com ela, você pode ver todos os
 * endpoints disponíveis e até testar a API diretamente pelo navegador.
 * 
 * Acesse: http://localhost:8080/swagger-ui.html
 */
@Configuration  // Indica que esta classe contém configurações do Spring
public class OpenApiConfig {

    /**
     * Cria e configura a documentação da API.
     * 
     * Define informações como:
     * - Título e descrição da API
     * - Versão atual
     * - Dados de contato do desenvolvedor
     * - Licença de uso
     */
    @Bean  // Indica que este método cria um objeto gerenciado pelo Spring
    public OpenAPI moviesBattleApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("Movies Battle API REST")
                        .description("API REST - Desafio Lets Code.")
                        .version("1.0")
                        .contact(new Contact()
                                .name("Igor Mascarenhas")
                                .url("https://www.linkedin.com/in/igor-mascarenhas/")
                                .email("igorsmascarenhas@gmail.com"))
                        .license(new License()
                                .name("MIT License")
                                .url("https://opensource.org/licenses/MIT")));
    }
}
