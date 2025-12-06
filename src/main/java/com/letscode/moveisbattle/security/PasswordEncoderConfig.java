package com.letscode.moveisbattle.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

/**
 * Configuração do encoder de senhas para a aplicação.
 * 
 * Esta classe configura o BCryptPasswordEncoder, que é usado pelo Spring Security
 * para criptografar senhas de usuários antes de armazená-las no banco de dados.
 * 
 * BCrypt é um algoritmo de hash adaptativo que:
 * - Adiciona salt automático (proteção contra rainbow tables)
 * - É computacionalmente custoso (proteção contra brute force)
 * - É considerado seguro para armazenamento de senhas
 */
@Configuration
public class PasswordEncoderConfig {
    
    /**
     * Cria e configura o bean BCryptPasswordEncoder.
     * 
     * @return Uma instância de BCryptPasswordEncoder para ser usada pela aplicação
     */
    @Bean
    public BCryptPasswordEncoder bCryptPasswordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
