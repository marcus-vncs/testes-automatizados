package com.letscode.moveisbattle.service;

import com.letscode.moveisbattle.model.request.GuessRequest;
import com.letscode.moveisbattle.model.response.ResultResponse;
import org.springframework.http.ResponseEntity;

/**
 * Interface de serviço para ações durante o jogo.
 * 
 * Responsabilidade:
 * - Processar palpites dos jogadores
 * 
 * Segue o Princípio da Responsabilidade Única (SRP):
 * - Foca apenas em processar palpites
 * - Não gerencia início/fim de jogos (isso é responsabilidade do GameLifecycleService)
 * 
 * Esta separação facilita:
 * - Testes focados em lógica de palpites
 * - Manutenção independente
 * - Possíveis melhorias na lógica de jogo sem afetar outras partes
 */
public interface GameplayService {
    
    /**
     * Processa um palpite do jogador.
     * 
     * O que acontece:
     * 1. Valida se o jogo existe e está ativo
     * 2. Verifica qual filme tem maior nota
     * 3. Compara com o palpite do jogador
     * 4. Atualiza pontuação (acertos/erros)
     * 5. Verifica se o jogo deve continuar ou terminar (3 erros = fim)
     * 6. Gera a próxima pergunta (se o jogo continuar)
     * 7. Retorna o resultado e próxima pergunta
     * 
     * @param guessRequest requisição com ID do jogo, filmes e palpite do jogador
     * @return ResponseEntity com resultado (acertou/errou) e próxima pergunta
     */
    ResponseEntity<ResultResponse> guess(GuessRequest guessRequest);
}

