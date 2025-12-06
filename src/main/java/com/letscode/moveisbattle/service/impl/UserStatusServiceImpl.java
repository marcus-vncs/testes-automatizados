package com.letscode.moveisbattle.service.impl;

import com.letscode.moveisbattle.model.UserStatus;
import com.letscode.moveisbattle.repository.UserStatusRepository;
import com.letscode.moveisbattle.service.UserStatusService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * Implementação do serviço de status de usuários.
 * 
 * Esta classe implementa a lógica de negócio para gerenciar estatísticas
 * e rankings dos jogadores.
 * 
 * Responsabilidades:
 * - Buscar estatísticas de jogadores
 * - Gerar rankings
 * - Atualizar pontuações
 * 
 * Observação: Esta implementação é simples porque delega direto para o repository.
 * Em um cenário mais complexo, aqui poderíamos adicionar:
 * - Cache de rankings
 * - Validações de dados
 * - Lógica adicional de cálculo de pontos
 */
@Service  // Indica que esta classe é um serviço gerenciado pelo Spring
@AllArgsConstructor  // Lombok cria um construtor com todos os campos
public class UserStatusServiceImpl implements UserStatusService {

    // Repositório para acessar status dos usuários no banco
    private final UserStatusRepository userStatusRepository;

    /**
     * Busca o status de um usuário específico.
     * 
     * Retorna todas as estatísticas do jogador:
     * - Acertos e erros acumulados
     * - Número de jogos
     * - Taxa de acerto
     * - Pontuação
     * 
     * @param id ID do usuário
     * @return Optional com UserStatus, ou vazio se não existir
     */
    @Override
    public Optional<UserStatus> getUserStatus(Long id) {
        return userStatusRepository.findById(id);
    }

    /**
     * Retorna o ranking dos melhores jogadores.
     * 
     * Busca os jogadores com maior pontuação, ordenados do maior para o menor.
     * O repository já faz a ordenação e limitação de resultados.
     * 
     * @param rankingSize quantidade de jogadores a retornar
     * @return lista ordenada com os melhores jogadores
     */
    @Override
    public List<UserStatus> getUserStatusRanking(Integer rankingSize) {
        return userStatusRepository.getRankingBySize(rankingSize);
    }

    /**
     * Salva ou atualiza o status de um usuário.
     * 
     * Usado principalmente após um jogo terminar, para atualizar:
     * - Estatísticas acumuladas
     * - Taxa de acerto recalculada
     * - Score atualizado no ranking
     * 
     * @param userStatus objeto com estatísticas atualizadas
     * @return UserStatus salvo/atualizado
     */
    @Override
    public UserStatus saveUserStatus(UserStatus userStatus) {
        return userStatusRepository.save(userStatus);
    }
}
