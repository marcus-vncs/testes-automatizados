package com.letscode.moveisbattle.model.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.letscode.moveisbattle.model.Question;
import lombok.*;

/**
 * Classe que representa a resposta de um palpite ou resultado do jogo.
 * 
 * Esta resposta pode conter diferentes informações dependendo da situação:
 * 
 * 1. Durante o jogo (após cada palpite):
 *    - Resultado do último palpite (acertou/errou)
 *    - Pontuação atual
 *    - Status do jogo (em andamento/encerrado)
 *    - Próxima pergunta
 * 
 * 2. Ao finalizar o jogo:
 *    - Pontuação final
 *    - Status do jogo (encerrado)
 *    - Estatísticas gerais
 * 
 * Os campos null não são incluídos no JSON (JsonInclude.NON_NULL)
 */
@Getter  // Lombok cria automaticamente os métodos get
@Setter  // Lombok cria automaticamente os métodos set
@NoArgsConstructor  // Lombok cria um construtor sem parâmetros
@AllArgsConstructor  // Lombok cria um construtor com todos os parâmetros
@JsonInclude(JsonInclude.Include.NON_NULL)  // Não inclui campos null no JSON de resposta
public class ResultResponse {
    
    // Resultado do último palpite: "CORRECT" ou "WRONG"
    private String lastGuessResult;
    
    // Pontuação atual do jogador (número de acertos)
    private Integer points;
    
    // Status do jogo: "ACTIVE" ou "FINISHED"
    private String gameStatus;
    
    // Próxima pergunta (se o jogo continuar)
    private Question lastQuestion;
    
    // ID da última pergunta respondida
    private String lastQuestionId;
    
    // ID do jogo
    private String gameId;

    /**
     * Construtor completo: usado após um palpite quando o jogo continua.
     * Inclui a próxima pergunta.
     */
    public ResultResponse(String lastGuessResult, Integer points, String gameStatus, Question lastQuestion, String gameId) {
        this.lastGuessResult = lastGuessResult;
        this.points = points;
        this.gameStatus = gameStatus;
        this.lastQuestion = lastQuestion;
        this.gameId = gameId;
    }

    /**
     * Construtor intermediário: usado quando há ID da questão mas não o objeto completo.
     */
    public ResultResponse(Integer points, String gameStatus, String lastQuestionId, String gameId) {
        this.points = points;
        this.gameStatus = gameStatus;
        this.lastQuestionId = lastQuestionId;
        this.gameId = gameId;
    }

    /**
     * Construtor simplificado: usado quando o jogo termina.
     * Retorna apenas pontuação final e status.
     */
    public ResultResponse(Integer points, String gameStatus, String gameId) {
        this.points = points;
        this.gameStatus = gameStatus;
        this.gameId = gameId;
    }
}
