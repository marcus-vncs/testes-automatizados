package com.letscode.moveisbattle.service;

import com.letscode.moveisbattle.model.request.RegistrationRequest;

/**
 * Interface de serviço para registro de novos usuários.
 * 
 * Responsabilidades:
 * - Processar registro de novos usuários
 * - Validar dados de cadastro
 * - Confirmar tokens de email
 * 
 * Este serviço orquestra todo o fluxo de registro:
 * 1. Validação dos dados
 * 2. Criação da conta
 * 3. Geração do token
 * 4. Envio do email
 * 5. Confirmação do email
 */
public interface RegistrationService {
    
    /**
     * Registra um novo usuário no sistema.
     * 
     * O que acontece:
     * 1. Valida se o email é válido
     * 2. Verifica se o email já está cadastrado
     * 3. Criptografa a senha
     * 4. Cria o usuário no banco (conta desativada)
     * 5. Gera um token de confirmação
     * 6. Envia email com link de confirmação
     * 
     * @param request dados do novo usuário (nome, sobrenome, email, senha)
     * @return mensagem de sucesso ou erro
     */
    String register(RegistrationRequest request);

    /**
     * Confirma o registro do usuário através do token.
     * 
     * O que acontece:
     * 1. Busca o token no banco
     * 2. Valida se o token existe
     * 3. Verifica se não expirou (15 minutos de validade)
     * 4. Verifica se já não foi usado
     * 5. Ativa a conta do usuário
     * 6. Marca o token como confirmado
     * 
     * @param token string do token enviado por email
     * @return mensagem de confirmação ou erro
     */
    String confirmToken(String token);
}
