package com.letscode.moveisbattle.model;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import javax.persistence.Entity;
import javax.persistence.Id;

/**
 * Entidade que representa as estatísticas e status de um jogador.
 * 
 * Esta classe mantém o histórico completo de desempenho do jogador:
 * - Respostas certas e erradas acumuladas ao longo do tempo
 * - Número total de quizzes/jogos realizados
 * - Taxa de acerto (userRate)
 * - Pontuação final (score)
 * 
 * Lógica de Cálculo:
 * - userRate = total de acertos / total de respostas
 *   Exemplo: 8 acertos de 10 respostas = 0.8 (80% de acerto)
 * 
 * - score = número de quizzes * userRate
 *   Exemplo: 5 quizzes com 80% de acerto = 5 * 0.8 = 4.0 pontos
 * 
 * O score favorece jogadores que:
 * - Jogam mais (aumenta multiplicador)
 * - Têm alta taxa de acerto (aumenta o valor de cada quiz)
 * 
 * Usado para gerar o ranking de jogadores.
 */
@Getter
@Setter
@NoArgsConstructor
@Entity
public class UserStatus {
    @Id
    private Long userId;
    
    /** Total de respostas corretas do jogador em todos os jogos */
    private Integer allTimeRightAnswers = 0;
    
    /** Total de respostas incorretas do jogador em todos os jogos */
    private Integer allTimeWrongAnswers = 0;
    
    /** Número total de quizzes/jogos que o jogador participou */
    private Integer quizzes = 0;
    
    /** Taxa de acerto do jogador (0.0 a 1.0, onde 1.0 = 100% de acerto) */
    private Double userRate = 0.0;
    
    /** Pontuação final calculada (quizzes * userRate) */
    private Double score = 0.0;

    public UserStatus(Long userId) {
        this.userId = userId;
    }

    /**
     * Atualiza as estatísticas do jogador após um jogo.
     * Calcula automaticamente a nova taxa de acerto e score.
     * 
     * @param rightAnswers Número de respostas corretas neste jogo
     * @param wrongAnswers Número de respostas incorretas neste jogo
     */
    public void setGameAnswersStatus(Integer rightAnswers, Integer wrongAnswers) {
        // Acumula respostas deste jogo no total
        this.allTimeRightAnswers += rightAnswers;
        this.allTimeWrongAnswers += wrongAnswers;
        this.quizzes += 1;

        // Calcula total de respostas
        Integer totalAnswers = allTimeRightAnswers + allTimeWrongAnswers;

        // Proteção contra divisão por zero
        // Se não há respostas, não faz cálculos
        if (totalAnswers == 0) return;

        // Calcula taxa de acerto (0.0 a 1.0)
        Double calcRate = (Double.valueOf(allTimeRightAnswers) / totalAnswers);
        setUserRate(calcRate);

        // Calcula score final (favorece quem joga mais e acerta mais)
        this.score = this.quizzes * this.userRate;
    }
}

