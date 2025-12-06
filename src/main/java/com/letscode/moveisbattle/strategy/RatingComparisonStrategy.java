package com.letscode.moveisbattle.strategy;

import com.letscode.moveisbattle.model.Movie;
import org.springframework.stereotype.Component;

/**
 * Estratégia de comparação de filmes baseada em rating (avaliação IMDB).
 * 
 * 📚 DESIGN PATTERN: Strategy Pattern
 * 
 * Por que usar Strategy Pattern aqui?
 * 
 * 1. Extensibilidade (Open/Closed Principle):
 *    - Podemos adicionar novas estratégias sem modificar código existente
 *    - Exemplo: futuramente criar PopularityComparisonStrategy, VotesComparisonStrategy
 * 
 * 2. Testabilidade:
 *    - Cada estratégia pode ser testada isoladamente
 *    - Fácil de mockar para testes do GameService
 * 
 * 3. Flexibilidade:
 *    - Podemos trocar a estratégia em tempo de execução
 *    - Podemos ter diferentes modos de jogo (por rating, por popularidade, etc)
 * 
 * Como adicionar nova estratégia (exemplo):
 * 
 * ```java
 * @Component
 * @Primary // ou usar @Qualifier para escolher
 * public class PopularityComparisonStrategy implements MovieComparisonStrategy {
 *     public String compare(Movie m1, Movie m2) {
 *         // Compara por número de votos, por exemplo
 *     }
 * }
 * ```
 * 
 * Dessa forma, o GameService continua funcionando sem alterações!
 */
@Component
public class RatingComparisonStrategy implements MovieComparisonStrategy {

    /**
     * Compara dois filmes baseado em seu rating (nota IMDB).
     * 
     * @param movie1 Primeiro filme a ser comparado
     * @param movie2 Segundo filme a ser comparado
     * @return ID do filme com maior rating, ou "same" se empatarem
     */
    @Override
    public String compare(Movie movie1, Movie movie2) {
        if (movie1.getRating() > movie2.getRating()) {
            return movie1.getId();
        } else if (movie1.getRating() < movie2.getRating()) {
            return movie2.getId();
        } else {
            // Empate: ambos têm o mesmo rating
            return "same";
        }
    }
}

