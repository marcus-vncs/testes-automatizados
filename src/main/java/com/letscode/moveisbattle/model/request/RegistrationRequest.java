package com.letscode.moveisbattle.model.request;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * Classe que representa a requisição de registro de um novo usuário.
 * 
 * Contém todas as informações necessárias para criar uma nova conta:
 * - Nome e sobrenome
 * - Email (será usado como login)
 * - Senha (será criptografada antes de salvar)
 * 
 * Esta classe é recebida no endpoint de registro (POST /api/user/registration)
 * 
 * Fluxo após receber esta requisição:
 * 1. Validar se o email é válido
 * 2. Verificar se o email já está cadastrado
 * 3. Criptografar a senha
 * 4. Criar o usuário no banco (desativado)
 * 5. Gerar token de confirmação
 * 6. Enviar email de confirmação
 */
@Getter  // Lombok cria automaticamente os métodos get
@AllArgsConstructor  // Lombok cria um construtor com todos os parâmetros
public class RegistrationRequest {
    
    // Primeiro nome do usuário
    private final String firstName;
    
    // Sobrenome do usuário
    private final String lastName;
    
    // Email (será usado como username para login)
    private final String email;
    
    // Senha em texto plano (será criptografada antes de salvar)
    private final String password;
}
