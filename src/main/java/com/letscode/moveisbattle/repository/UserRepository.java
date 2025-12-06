package com.letscode.moveisbattle.repository;

import com.letscode.moveisbattle.model.AppUser;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

/**
 * Repositório para acesso aos dados de usuários.
 * 
 * Responsável por:
 * - Buscar usuários no banco de dados
 * - Salvar novos usuários
 * - Atualizar dados de usuários
 * - Ativar contas após confirmação de email
 * 
 * Herda de JpaRepository, que fornece métodos prontos como:
 * - save() - salvar/atualizar usuário
 * - findById() - buscar por ID
 * - delete() - remover usuário
 * 
 * Além disso, define métodos customizados específicos para este sistema.
 */
@Repository  // Indica que esta interface é um repositório do Spring
@Transactional(readOnly = true)  // Por padrão, todas as operações são somente leitura (otimização)
public interface UserRepository extends JpaRepository<AppUser, Long> {
    
    /**
     * Busca um usuário pelo email.
     * 
     * Usado principalmente no login, para verificar se o email existe
     * e recuperar os dados do usuário (incluindo senha para comparação).
     * 
     * Spring Data JPA cria a query automaticamente baseado no nome do método!
     * "findByEmail" vira: SELECT * FROM app_user WHERE email = ?
     * 
     * @param email email do usuário
     * @return Optional com o usuário encontrado, ou vazio se não existir
     */
    Optional<AppUser> findByEmail(String email);

    /**
     * Ativa a conta de um usuário (após confirmar email).
     * 
     * Muda o campo 'enabled' para TRUE, permitindo que o usuário faça login.
     * 
     * @param email email do usuário a ser ativado
     * @return número de registros atualizados (deve ser 1 se encontrou o usuário)
     */
    @Transactional  // Remove o readOnly para esta operação específica (vai modificar dados)
    @Modifying  // Indica que esta query modifica dados (UPDATE)
    @Query("UPDATE AppUser a " +
            "SET a.enabled = TRUE WHERE a.email = ?1")
    int enableAppUser(String email);

}
