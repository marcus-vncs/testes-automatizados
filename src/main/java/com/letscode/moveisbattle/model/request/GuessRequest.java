package com.letscode.moveisbattle.model.request;

import lombok.*;

/**
 * Classe que representa a requisição de palpite do jogador.
 * 
 * Quando o jogador faz um palpite, ele envia:
 * - Em qual jogo está jogando (gameId)
 * - Quais são os dois filmes da pergunta (movie01 e movie02)
 * - Qual filme ele acha que tem maior nota (guess)
 * 
 * O backend vai:
 * 1. Validar se o jogo existe e está ativo
 * 2. Verificar as notas reais dos filmes
 * 3. Comparar com o palpite do jogador
 * 4. Retornar se acertou ou errou
 */
@Getter  // Lombok cria automaticamente os métodos get
public class GuessRequest {
    
    // ID do jogo em andamento
    private String gameId;
    
    // ID do primeiro filme da pergunta
    private String movie01;
    
    // ID do segundo filme da pergunta
    private String movie02;
    
    // ID do filme que o jogador acredita ter a maior nota
    private String guess;

    /**
     * Construtor para criar uma requisição de palpite.
     * 
     * @param gameId ID do jogo
     * @param movie01 ID do primeiro filme
     * @param movie02 ID do segundo filme
     * @param guess ID do filme escolhido como resposta
     */
    public GuessRequest(String gameId, String movie01, String movie02, String guess) {
        this.gameId = gameId;
        this.movie01 = movie01;
        this.movie02 = movie02;
        this.guess = guess;
    }
}
