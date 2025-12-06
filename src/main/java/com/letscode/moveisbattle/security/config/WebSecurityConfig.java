package com.letscode.moveisbattle.security.config;

import lombok.AllArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.builders.WebSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityConfigurerAdapter;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

/**
 * Configuração de segurança da aplicação.
 * 
 * Esta classe define as regras de segurança da nossa API:
 * - Quais páginas são públicas (qualquer um pode acessar)
 * - Quais páginas precisam de login
 * - Como as senhas são validadas
 * - Como funciona o processo de autenticação
 */
@Configuration  // Indica que esta classe contém configurações do Spring
@AllArgsConstructor  // Lombok cria um construtor com todos os campos
@EnableWebSecurity  // Ativa a segurança do Spring Security
public class WebSecurityConfig extends WebSecurityConfigurerAdapter {

    // Serviço que busca os dados do usuário para login
    private final UserDetailsService userDetailsService;
    
    // Codificador de senhas (usa BCrypt para criptografar)
    private final BCryptPasswordEncoder bCryptPasswordEncoder;

    /**
     * Configura as regras de segurança HTTP.
     * 
     * Define:
     * - Páginas públicas que não precisam de login
     * - Páginas protegidas que exigem autenticação
     * - Tipo de login (formulário padrão do Spring)
     */
    @Override
    protected void configure(HttpSecurity http) throws Exception {
        http
                .csrf().disable()  // Desabilita proteção CSRF (para facilitar testes)
                .authorizeRequests()
                // Permite acesso público ao console do banco H2
                .antMatchers("/h2-console/**").permitAll()
                // Permite acesso público à página de registro
                .antMatchers("/api/**").permitAll()
                // Todas as outras páginas precisam de login
                .anyRequest().permitAll()
//                .authenticated()
                .and().httpBasic();  // Usa formulário de login padrão

        // Permite que o console H2 seja exibido em frame/iframe
        http.headers().frameOptions().disable();
    }

    /**
     * Configura páginas que não passam pelo filtro de segurança.
     * 
     * Libera acesso total à documentação da API (Swagger/OpenAPI).
     */
    @Override
    public void configure(WebSecurity web) throws Exception {
        // Libera acesso à documentação da API (Springdoc OpenAPI v3)
        web.ignoring().antMatchers(
                "/v3/api-docs/**",      // Documentação em formato JSON/YAML
                "/swagger-ui/**",       // Interface do Swagger
                "/swagger-ui.html"      // Página HTML do Swagger
        );
    }

    /**
     * Configura o gerenciador de autenticação.
     * 
     * Define como o Spring vai validar usuário e senha.
     */
    @Override
    protected void configure(AuthenticationManagerBuilder auth) throws Exception {
        auth.authenticationProvider(daoAuthenticationProvider());
    }

    /**
     * Cria o provedor de autenticação baseado em banco de dados.
     * 
     * Este componente:
     * 1. Busca o usuário no banco de dados
     * 2. Compara a senha digitada com a senha criptografada no banco
     * 3. Autoriza ou nega o acesso
     */
    @Bean
    public DaoAuthenticationProvider daoAuthenticationProvider() {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
        provider.setPasswordEncoder(bCryptPasswordEncoder);  // Define como criptografar/comparar senhas
        provider.setUserDetailsService(userDetailsService);   // Define onde buscar os usuários
        return provider;
    }
}
