package com.letscode.moveisbattle.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * DTO (Data Transfer Object) para dados de um novo usuário registrado.
 * 
 * Este objeto é usado internamente durante o processo de registro,
 * carregando as informações do usuário recém-criado junto com seu token
 * de confirmação.
 * 
 * Fluxo de uso:
 * 1. Usuário se registra
 * 2. Sistema cria a conta e gera um token
 * 3. NewUserDTO armazena ambas as informações
 * 4. Token é enviado por email para confirmação
 */
@Getter  // Lombok cria automaticamente os métodos get para todos os campos
@AllArgsConstructor  // Lombok cria um construtor com todos os parâmetros
public class NewUserDTO {
    
    // ID do usuário recém-criado no banco de dados
    private Long userId;
    
    // Token único para confirmação de email
    private String userToken;
}
