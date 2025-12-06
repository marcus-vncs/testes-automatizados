package com.letscode.moveisbattle.service.impl;

import com.letscode.moveisbattle.dto.NewUserDTO;
import com.letscode.moveisbattle.model.AppUser;
import com.letscode.moveisbattle.model.ConfirmationToken;
import com.letscode.moveisbattle.model.UserPrincipal;
import com.letscode.moveisbattle.repository.UserRepository;
import com.letscode.moveisbattle.service.ConfirmationTokenService;
import com.letscode.moveisbattle.service.UserService;
import lombok.AllArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Implementação do serviço de usuários.
 * 
 * Esta classe gerencia usuários e integra com Spring Security.
 * 
 * Responsabilidades:
 * - Buscar usuários para login (loadUserByUsername)
 * - Criar novos usuários
 * - Criptografar senhas
 * - Gerar tokens de confirmação
 * - Ativar contas
 * 
 * Integração com Spring Security:
 * - Implementa UserDetailsService para autenticação
 * - Usa UserPrincipal como adaptador (Princípio da Responsabilidade Única)
 * - Separa lógica de domínio da lógica de segurança
 */
@Service  // Indica que esta classe é um serviço gerenciado pelo Spring
@AllArgsConstructor  // Lombok cria um construtor com todos os campos
public class UserServiceImpl implements UserService {

    // Repositório para acessar usuários no banco
    private final UserRepository userRepository;
    
    // Codificador de senhas (BCrypt)
    private final BCryptPasswordEncoder bCryptPasswordEncoder;
    
    // Serviço para gerenciar tokens de confirmação
    private final ConfirmationTokenService confirmationTokenService;

    // Mensagem de erro padrão para usuário não encontrado
    private static final String USER_NOT_FOUND_MSG = "User with email %s not found";

    /**
     * Busca um usuário pelo email (username) para autenticação.
     * 
     * Este método é chamado automaticamente pelo Spring Security durante o login.
     * 
     * Fluxo:
     * 1. Busca usuário no banco pelo email
     * 2. Se não encontrar, lança exceção
     * 3. Se encontrar, converte para UserPrincipal (adaptador)
     * 4. Spring Security usa o UserPrincipal para validar senha e permissões
     * 
     * Padrão Adapter:
     * - Usa UserPrincipal para separar domínio (AppUser) de segurança (UserDetails)
     * - Segue o Princípio da Responsabilidade Única (SRP)
     * 
     * @param email email do usuário (usado como username)
     * @return UserDetails (UserPrincipal) para autenticação
     * @throws UsernameNotFoundException se usuário não existir
     */
    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        // Busca o usuário no banco
        AppUser appUser = userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException(String.format(USER_NOT_FOUND_MSG, email)));
        
        // Converte AppUser para UserPrincipal (padrão Adapter)
        // Isso separa a lógica de domínio da lógica de segurança
        return new UserPrincipal(appUser);
    }

    /**
     * Cadastra um novo usuário no sistema.
     * 
     * Fluxo completo:
     * 1. Valida se o email já está em uso
     * 2. Criptografa a senha (BCrypt)
     * 3. Salva o usuário no banco (conta desativada)
     * 4. Gera um token de confirmação (UUID)
     * 5. Cria o ConfirmationToken com validade de 15 minutos
     * 6. Salva o token no banco
     * 7. Retorna ID do usuário e token
     * 
     * O token deve ser enviado por email para o usuário confirmar.
     * 
     * @param appUser dados do novo usuário
     * @return NewUserDTO com ID do usuário e token de confirmação
     * @throws IllegalStateException se o email já estiver em uso
     */
    @Override
    public NewUserDTO signUpUser(AppUser appUser) {
        // Validação: email já existe?
        boolean userExists = userRepository.findByEmail(appUser.getEmail()).isPresent();

        if (userExists) {
            throw new IllegalStateException("Email already taken!");
        }

        // Criptografa a senha com BCrypt
        // A senha original é substituída pela versão criptografada
        String encodedPassword = bCryptPasswordEncoder.encode(appUser.getPassword());
        appUser.setPassword(encodedPassword);

        // Salva o usuário no banco (conta desativada por padrão)
        AppUser savedUser = userRepository.save(appUser);

        // Gera um token único usando UUID
        String token = UUID.randomUUID().toString();

        // Cria o token de confirmação com validade de 15 minutos
        ConfirmationToken confirmationToken = new ConfirmationToken(
                token,
                LocalDateTime.now(),                    // Data de criação
                LocalDateTime.now().plusMinutes(15),     // Data de expiração
                appUser
        );

        // Salva o token no banco
        confirmationTokenService.saveConfirmationToken(confirmationToken);

        // Retorna ID do usuário e token para ser enviado por email
        return new NewUserDTO(savedUser.getId(), token);
    }

    /**
     * Ativa a conta de um usuário.
     * 
     * Muda o campo 'enabled' para true, permitindo login.
     * Chamado após o usuário confirmar o email.
     * 
     * @param email email do usuário a ser ativado
     * @return número de registros atualizados (deve ser 1)
     */
    @Override
    public int enableAppUser(String email) {
        return userRepository.enableAppUser(email);
    }
}
