package com.letscode.moveisbattle.model;

import com.letscode.moveisbattle.model.enums.UserRole;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import javax.persistence.*;

/**
 * Entidade que representa um usuário da aplicação.
 * 
 * Esta classe armazena todas as informações de cadastro do usuário:
 * - Dados pessoais (nome, sobrenome, email)
 * - Credenciais de acesso (senha criptografada)
 * - Status da conta (bloqueada ou ativa)
 * - Perfil de acesso (usuário comum ou admin)
 * 
 * Segue o Princípio da Responsabilidade Única (SRP):
 * - Apenas gerencia dados do usuário
 * - Não contém lógica de negócio (isso fica nos services)
 * - Integração com Spring Security é feita através da classe UserPrincipal
 */
@Getter  // Lombok cria automaticamente os métodos get
@Setter  // Lombok cria automaticamente os métodos set
@EqualsAndHashCode  // Lombok cria os métodos equals() e hashCode()
@NoArgsConstructor  // Lombok cria um construtor sem parâmetros (necessário para JPA)
@Entity  // Indica que esta classe é uma tabela no banco de dados
public class AppUser {

    // Configuração do gerador de IDs automáticos
    @SequenceGenerator(
            name = "user_sequence",
            sequenceName = "user_sequence",
            allocationSize = 1  // Incrementa de 1 em 1
    )
    @Id  // Indica que este campo é a chave primária
    @GeneratedValue(
            strategy = GenerationType.SEQUENCE,
            generator = "user_sequence"
    )
    private Long id;
    
    // Dados pessoais
    private String firstName;   // Primeiro nome
    private String lastName;    // Sobrenome
    private String email;       // Email (usado como login)
    
    // Credencial de acesso (senha criptografada com BCrypt)
    private String password;
    
    // Perfil/papel do usuário (USER ou ADMIN)
    @Enumerated(EnumType.STRING)  // Salva o nome do enum no banco, não o número
    private UserRole appUserRole;
    
    // Status da conta
    private Boolean locked = false;   // true = conta bloqueada (não pode logar)
    private Boolean enabled = false;  // true = conta ativada (confirmou email)

    /**
     * Construtor para criar um novo usuário.
     * 
     * Usado durante o registro de novos usuários.
     * Por padrão, a conta vem desativada (enabled=false) até confirmar o email.
     */
    public AppUser(String firstName, String lastName, String email, String password, UserRole appUserRole) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.password = password;
        this.appUserRole = appUserRole;
    }
}
