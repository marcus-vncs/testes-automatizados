package com.letscode.moveisbattle.model;

import lombok.*;

import javax.persistence.*;
import java.time.LocalDateTime;

/**
 * Entidade que representa um token de confirmação de email.
 * 
 * Quando um novo usuário se registra, geramos um token único e enviamos
 * por email. O usuário deve clicar no link com o token para ativar sua conta.
 * 
 * Fluxo de uso:
 * 1. Usuário se cadastra
 * 2. Sistema gera um ConfirmationToken
 * 3. Email é enviado com link contendo o token
 * 4. Usuário clica no link
 * 5. Sistema valida o token e ativa a conta
 * 
 * Segurança:
 * - Token expira em 15 minutos
 * - Só pode ser usado uma vez
 */
@Getter  // Lombok cria automaticamente os métodos get
@Setter  // Lombok cria automaticamente os métodos set
@EqualsAndHashCode  // Lombok cria os métodos equals() e hashCode()
@NoArgsConstructor  // Lombok cria um construtor sem parâmetros (necessário para JPA)
@AllArgsConstructor  // Lombok cria um construtor com todos os parâmetros
@Entity  // Indica que esta classe é uma tabela no banco de dados
public class ConfirmationToken {

    // Configuração do gerador de IDs automáticos
    @SequenceGenerator(
            name = "confirmation_token_sequence",
            sequenceName = "confirmation_token_sequence",
            allocationSize = 1  // Incrementa de 1 em 1
    )
    @Id  // Indica que este campo é a chave primária
    @GeneratedValue(
            strategy = GenerationType.SEQUENCE,
            generator = "confirmation_token_sequence"
    )
    private Long id;
    
    // Token único gerado (UUID)
    @Column(nullable = false)  // Campo obrigatório
    private String token;
    
    // Data e hora de criação do token
    @Column(nullable = false)  // Campo obrigatório
    private LocalDateTime createdAt;
    
    // Data e hora de expiração (geralmente 15 minutos após criação)
    @Column(nullable = false)  // Campo obrigatório
    private LocalDateTime expiresAt;
    
    // Data e hora em que o token foi confirmado (null = ainda não confirmado)
    private LocalDateTime confirmedAt;
    
    // Relacionamento: cada token pertence a um usuário
    @ManyToOne  // Muitos tokens podem pertencer a um usuário
    @JoinColumn(
            nullable = false,  // Campo obrigatório
            name = "app_user_id"  // Nome da coluna no banco
    )
    private AppUser appUser;

    /**
     * Construtor para criar um novo token de confirmação.
     * 
     * @param token código único gerado
     * @param createdAt momento da criação
     * @param expiresAt momento da expiração
     * @param appUser usuário dono do token
     */
    public ConfirmationToken(String token, LocalDateTime createdAt, LocalDateTime expiresAt, AppUser appUser) {
        this.token = token;
        this.createdAt = createdAt;
        this.expiresAt = expiresAt;
        this.appUser = appUser;
    }
}
