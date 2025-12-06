package com.letscode.moveisbattle.service.impl;

import com.letscode.moveisbattle.dto.NewUserDTO;
import com.letscode.moveisbattle.model.AppUser;
import com.letscode.moveisbattle.model.ConfirmationToken;
import com.letscode.moveisbattle.model.UserStatus;
import com.letscode.moveisbattle.model.enums.UserRole;
import com.letscode.moveisbattle.model.request.RegistrationRequest;
import com.letscode.moveisbattle.service.ConfirmationTokenService;
import com.letscode.moveisbattle.service.RegistrationService;
import com.letscode.moveisbattle.service.UserService;
import com.letscode.moveisbattle.service.UserStatusService;
import com.letscode.moveisbattle.validator.EmailValidator;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * Implementação do serviço de registro de usuários.
 * 
 * Esta classe orquestra todo o processo de cadastro de novos usuários:
 * 1. Valida o email
 * 2. Cria o usuário (conta desativada)
 * 3. Cria o status inicial do usuário
 * 4. Gera token de confirmação
 * 5. Confirma o email (quando o usuário clicar no link)
 * 
 * Responsabilidades:
 * - Validar dados de entrada
 * - Coordenar criação de usuário e status
 * - Gerenciar tokens de confirmação
 * - Ativar contas após confirmação
 */
@Service  // Indica que esta classe é um serviço gerenciado pelo Spring
@AllArgsConstructor  // Lombok cria um construtor com todos os campos
public class RegistrationServiceImpl implements RegistrationService {

    // Serviço para gerenciar usuários
    private final UserService userService;
    
    // Serviço para gerenciar estatísticas dos usuários
    private final UserStatusService userStatusService;
    
    // Validador de email
    private final EmailValidator emailValidator;
    
    // Serviço para gerenciar tokens de confirmação
    private final ConfirmationTokenService confirmationTokenService;

    /**
     * Registra um novo usuário no sistema.
     * 
     * Fluxo completo:
     * 1. Valida se o email é válido (formato)
     * 2. Cria o usuário (userService valida se email já existe)
     * 3. Cria o status inicial do usuário (pontuação zerada)
     * 4. Retorna o token de confirmação
     * 
     * O token deve ser enviado por email para o usuário confirmar.
     * 
     * @param request dados do novo usuário (nome, sobrenome, email, senha)
     * @return token de confirmação a ser enviado por email
     * @throws IllegalStateException se o email for inválido
     */
    @Override
    public String register(RegistrationRequest request) {
        // Valida formato do email
        boolean isValidEmail = emailValidator.test(request.getEmail());

        if (!isValidEmail) {
            throw new IllegalStateException("Email not valid!");
        }

        // Cria o usuário (conta desativada) e gera token
        // O userService já valida se o email está em uso
        NewUserDTO newUserDTO = userService.signUpUser(new AppUser(
                request.getFirstName(),
                request.getLastName(),
                request.getEmail(),
                request.getPassword(),
                UserRole.USER  // Por padrão, novos usuários são tipo USER
        ));

        // Cria o status inicial do usuário (pontuação zerada)
        UserStatus userStatus = new UserStatus(newUserDTO.getUserId());
        userStatusService.saveUserStatus(userStatus);

        // Retorna o token que deve ser enviado por email
        return newUserDTO.getUserToken();
    }

    /**
     * Confirma o registro do usuário através do token.
     * 
     * Fluxo de validação:
     * 1. Busca o token no banco
     * 2. Valida se existe
     * 3. Valida se não foi usado antes
     * 4. Valida se não expirou (15 minutos)
     * 5. Marca token como confirmado
     * 6. Ativa a conta do usuário
     * 
     * Após isso, o usuário pode fazer login normalmente.
     * 
     * @param token string do token enviado por email
     * @return mensagem "confirmed" se sucesso
     * @throws IllegalStateException se token inválido, expirado ou já usado
     */
    @Override
    @Transactional  // Garante que todas as operações sejam executadas ou nenhuma
    public String confirmToken(String token) {
        // Busca o token no banco
        ConfirmationToken confirmationToken = confirmationTokenService.getToken(token)
                .orElseThrow(() ->
                        new IllegalStateException("Token not found"));

        // Validação: token já foi usado?
        if (confirmationToken.getConfirmedAt() != null) {
            throw new IllegalStateException("email already confirmed");
        }

        // Validação: token expirou?
        LocalDateTime expiredAt = confirmationToken.getExpiresAt();

        if (expiredAt.isBefore(LocalDateTime.now())) {
            throw new IllegalStateException("token expired");
        }

        // Marca o token como confirmado (registra data/hora)
        confirmationTokenService.setConfirmedAt(token);

        // Ativa a conta do usuário (enabled = true)
        userService.enableAppUser(
                confirmationToken.getAppUser().getEmail());

        return "confirmed";
    }
}
