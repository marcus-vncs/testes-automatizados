package com.letscode.moveisbattle.repository;

import com.letscode.moveisbattle.model.ConfirmationToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;

/**
 * Repositório para acesso aos dados de tokens de confirmação.
 * 
 * Responsável por:
 * - Buscar tokens no banco de dados
 * - Marcar tokens como confirmados
 * 
 * Este repositório é usado durante o processo de confirmação de email.
 * 
 * Herda de JpaRepository, que fornece métodos prontos:
 * - save() - salvar token
 * - findById() - buscar por ID
 * - delete() - remover token
 * E muitos outros!
 */
@Repository  // Indica que esta interface é um repositório do Spring
public interface ConfirmationTokenRepository extends JpaRepository<ConfirmationToken, Long> {

    /**
     * Busca um token específico no banco de dados.
     * 
     * Usado quando o usuário clica no link de confirmação do email.
     * 
     * @param token string única do token
     * @return Optional com o token encontrado, ou vazio se não existir
     */
    Optional<ConfirmationToken> findByToken(String token);

    /**
     * Marca um token como confirmado, registrando a data/hora da confirmação.
     * 
     * Quando o usuário confirma o email, este método é chamado para
     * registrar o momento exato da confirmação.
     * 
     * @param token string do token a ser confirmado
     * @param confirmedAt data e hora da confirmação
     * @return número de registros atualizados (deve ser 1 se encontrou o token)
     */
    @Transactional  // Garante que a operação seja feita em uma transação
    @Modifying  // Indica que esta query modifica dados (UPDATE, DELETE, etc)
    @Query("UPDATE ConfirmationToken c " +
            "SET c.confirmedAt = ?2 " +
            "WHERE c.token = ?1")
    int updateConfirmedAt(String token,
                          LocalDateTime confirmedAt);
}
