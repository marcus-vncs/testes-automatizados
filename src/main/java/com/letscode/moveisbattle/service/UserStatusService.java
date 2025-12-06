package com.letscode.moveisbattle.service;

import com.letscode.moveisbattle.model.UserStatus;

import java.util.List;
import java.util.Optional;

/**
 * Interface de serviço para gerenciar status e estatísticas dos usuários.
 * 
 * Responsabilidades:
 * - Buscar estatísticas de jogadores
 * - Atualizar pontuações após cada jogo
 * - Gerar rankings dos melhores jogadores
 * 
 * Este serviço mantém o histórico de desempenho de cada jogador:
 * - Total de acertos e erros
 * - Número de jogos realizados
 * - Taxa de acerto
 * - Pontuação final (score)
 */
public interface UserStatusService {
    
    /**
     * Busca o status de um usuário específico.
     * 
     * Retorna as estatísticas completas do jogador:
     * - Acertos e erros acumulados
     * - Número de jogos
     * - Taxa de acerto
     * - Pontuação
     * 
     * @param id ID do usuário
     * @return Optional com o UserStatus, ou vazio se não existir
     */
    Optional<UserStatus> getUserStatus(Long id);

    /**
     * Retorna o ranking dos melhores jogadores.
     * 
     * Busca os jogadores com maior pontuação, ordenados do maior para o menor.
     * 
     * Exemplo:
     * - getUserStatusRanking(10) retorna o Top 10
     * - getUserStatusRanking(100) retorna o Top 100
     * 
     * @param rankingSize quantidade de jogadores a retornar
     * @return lista ordenada com os melhores jogadores
     */
    List<UserStatus> getUserStatusRanking(Integer rankingSize);

    /**
     * Salva ou atualiza o status de um usuário.
     * 
     * Usado principalmente após um jogo terminar, para:
     * - Atualizar estatísticas
     * - Recalcular taxa de acerto
     * - Atualizar score no ranking
     * 
     * @param userStatus objeto com as estatísticas atualizadas
     * @return UserStatus salvo/atualizado
     */
    UserStatus saveUserStatus(UserStatus userStatus);
}
