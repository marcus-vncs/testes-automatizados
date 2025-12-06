package com.letscode.moveisbattle.service;

import com.letscode.moveisbattle.model.Question;
import com.letscode.moveisbattle.model.response.ResultResponse;
import org.springframework.http.ResponseEntity;

/**
 * Interface de serviço para gerenciar o ciclo de vida de jogos.
 * 
 * Responsabilidades:
 * - Iniciar novos jogos
 * - Encerrar jogos em andamento
 * 
 * Segue o Princípio da Responsabilidade Única (SRP):
 * - Foca apenas em iniciar e parar jogos
 * - Não processa palpites (isso é responsabilidade do GameplayService)
 * 
 * Esta separação facilita:
 * - Manutenção do código
 * - Testes unitários
 * - Reutilização em diferentes contextos
 */
public interface GameLifecycleService {
    
    /**
     * Inicia um novo jogo para um usuário.
     * 
     * O que acontece:
     * 1. Cria um novo registro de jogo no banco
     * 2. Gera a primeira pergunta (par de filmes)
     * 3. Retorna a pergunta para o jogador
     * 
     * @param userId ID do usuário que está iniciando o jogo
     * @return ResponseEntity com a primeira pergunta
     */
    ResponseEntity<Question> startGame(Long userId);

    /**
     * Encerra um jogo em andamento.
     * 
     * O que acontece:
     * 1. Valida se o jogo pertence ao usuário
     * 2. Marca o jogo como finalizado
     * 3. Calcula a pontuação final
     * 4. Atualiza o ranking do usuário
     * 5. Retorna os resultados finais
     * 
     * @param userId ID do usuário que está encerrando o jogo
     * @param gameId ID do jogo a ser encerrado
     * @return ResponseEntity com os resultados finais (pontos, acertos, erros)
     */
    ResponseEntity<ResultResponse> stopGame(Long userId, String gameId);
}

