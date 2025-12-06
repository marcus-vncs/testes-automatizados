package com.letscode.moveisbattle.service;

import com.letscode.moveisbattle.dto.NewUserDTO;
import com.letscode.moveisbattle.model.AppUser;
import org.springframework.security.core.userdetails.UserDetailsService;

/**
 * Interface de serviço para gerenciar usuários.
 * 
 * Estende UserDetailsService do Spring Security para integração com autenticação.
 * 
 * Responsabilidades:
 * - Criar novos usuários
 * - Buscar usuários (usado no login)
 * - Ativar contas de usuários
 * - Integrar com Spring Security
 * 
 * A extensão de UserDetailsService permite que o Spring Security
 * use este serviço para buscar usuários durante o processo de login.
 */
public interface UserService extends UserDetailsService {
    
    /**
     * Cadastra um novo usuário no sistema.
     * 
     * O que acontece:
     * 1. Verifica se o email já existe
     * 2. Criptografa a senha
     * 3. Salva o usuário no banco (conta desativada)
     * 4. Cria um status inicial para o usuário
     * 5. Gera um token de confirmação
     * 6. Retorna o ID do usuário e o token
     * 
     * @param appUser objeto com dados do novo usuário
     * @return NewUserDTO com ID do usuário e token de confirmação
     */
    NewUserDTO signUpUser(AppUser appUser);

    /**
     * Ativa a conta de um usuário.
     * 
     * Muda o campo 'enabled' para true, permitindo que o usuário faça login.
     * Chamado após a confirmação do email.
     * 
     * @param email email do usuário a ser ativado
     * @return número de registros atualizados (deve ser 1)
     */
    int enableAppUser(String email);
}
