package com.letscode.moveisbattle.model;

import com.letscode.moveisbattle.dto.MovieDTO;
import lombok.*;

/**
 * Classe que representa uma pergunta do jogo.
 * 
 * Cada pergunta consiste em:
 * - Um par de filmes/séries
 * - O desafio: adivinhar qual tem a maior nota no IMDb
 * 
 * A questionId é formada pela combinação:
 * gameId + id do filme 1 + id do filme 2
 * 
 * Isso garante que cada combinação de filmes seja única dentro de um jogo.
 * 
 * Importante: Os filmes são enviados como MovieDTO, que NÃO inclui a nota!
 * Assim o jogador não consegue ver a resposta.
 */
@Getter  // Lombok cria automaticamente os métodos get
@Setter  // Lombok cria automaticamente os métodos set
@NoArgsConstructor  // Lombok cria um construtor sem parâmetros
public class Question {
    
    // ID único da pergunta (formado por: gameId + idFilme1 + idFilme2)
    private String questionId;
    
    // ID do jogo ao qual esta pergunta pertence
    private String gameId;
    
    // Primeiro filme da comparação (sem a nota!)
    private MovieDTO movie01;
    
    // Segundo filme da comparação (sem a nota!)
    private MovieDTO movie02;

    /**
     * Construtor para criar uma nova pergunta.
     * 
     * Gera automaticamente o questionId combinando:
     * - ID do jogo
     * - ID do primeiro filme
     * - ID do segundo filme
     * 
     * @param gameId ID do jogo
     * @param movie01 primeiro filme
     * @param movie02 segundo filme
     */
    public Question(String gameId, MovieDTO movie01, MovieDTO movie02) {
        this.questionId = gameId + movie01.getId() + movie02.getId();
        this.gameId = gameId;
        this.movie01 = movie01;
        this.movie02 = movie02;
    }
}
