package com.letscode.moveisbattle.repository;


import com.letscode.moveisbattle.model.UserStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repositório para acesso aos dados de status dos usuários.
 * 
 * Responsável por:
 * - Buscar estatísticas de jogadores
 * - Salvar/atualizar pontuações
 * - Gerar rankings dos melhores jogadores
 * 
 * Herda de JpaRepository, que fornece métodos como:
 * - save() - salvar/atualizar status
 * - findById() - buscar status de um usuário
 * - findAll() - buscar status de todos os usuários
 * 
 * Além disso, define queries customizadas para ranking.
 */
@Repository  // Indica que esta interface é um repositório do Spring
public interface UserStatusRepository extends JpaRepository<UserStatus, Long> {
    
    /**
     * Busca o ranking dos melhores jogadores.
     * 
     * Retorna os jogadores com maior pontuação (score) em ordem decrescente.
     * 
     * A query ordena por SCORE (maior primeiro) e limita a quantidade de resultados.
     * 
     * Exemplo de uso:
     * - getRankingBySize(10) retorna os Top 10 jogadores
     * - getRankingBySize(100) retorna os Top 100 jogadores
     * 
     * Usa native query (SQL puro) ao invés de JPQL.
     * 
     * @param rankingSize quantidade de jogadores a retornar
     * @return lista ordenada com os melhores jogadores
     */
    @Query(nativeQuery = true, value = "SELECT * FROM USER_STATUS ORDER BY SCORE DESC LIMIT :rankingSize")
    List<UserStatus> getRankingBySize(@Param("rankingSize") int rankingSize);
}
