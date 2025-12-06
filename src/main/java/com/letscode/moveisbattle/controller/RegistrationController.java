package com.letscode.moveisbattle.controller;

import com.letscode.moveisbattle.model.request.RegistrationRequest;
import com.letscode.moveisbattle.service.RegistrationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * Controlador REST para registro de novos usuários.
 * 
 * Gerencia o processo de cadastro, que inclui:
 * 1. Receber os dados do novo usuário
 * 2. Validar as informações
 * 3. Criar a conta (inicialmente desativada)
 * 4. Enviar email de confirmação
 * 5. Ativar a conta quando o usuário confirmar o email
 * 
 * Este é o único controller que não exige autenticação!
 */
@RestController  // Indica que esta classe é um controller REST
@AllArgsConstructor  // Lombok cria um construtor com todos os campos
@RequestMapping(path = "/api/user/registration")  // Define o caminho base: /api/user/registration
@Tag(name = "Registration", description = "API de registro de usuários")  // Documenta no Swagger
public class RegistrationController {

    // Serviço que contém a lógica de registro de usuários
    private final RegistrationService registrationService;

    /**
     * Cadastra um novo usuário na aplicação.
     * 
     * Rota: POST /api/user/registration
     * 
     * O que acontece:
     * 1. Valida se o email é válido
     * 2. Verifica se o email já está em uso
     * 3. Criptografa a senha
     * 4. Cria o usuário no banco (conta desativada)
     * 5. Gera um token de confirmação
     * 6. Envia email com link de confirmação
     * 
     * @param request dados do usuário (nome, sobrenome, email, senha)
     * @return mensagem de sucesso ou erro
     */
    @PostMapping
    @Operation(summary = "Cadastrar um novo usuário")
    public String register(@RequestBody RegistrationRequest request) {
        return registrationService.register(request);
    }

    /**
     * Confirma o cadastro do usuário através do token enviado por email.
     * 
     * Rota: GET /api/user/registration/confirm?token=abc123
     * 
     * O que acontece:
     * 1. Valida o token recebido
     * 2. Verifica se o token não expirou (15 minutos de validade)
     * 3. Ativa a conta do usuário
     * 4. Marca o token como usado
     * 
     * @param token código único enviado por email
     * @return mensagem de confirmação ou erro
     */
    @GetMapping(path = "confirm")
    @Operation(summary = "Confirmar token de novo usuário")
    public String confirm(@RequestParam("token") String token) {
        return registrationService.confirmToken(token);
    }

}
