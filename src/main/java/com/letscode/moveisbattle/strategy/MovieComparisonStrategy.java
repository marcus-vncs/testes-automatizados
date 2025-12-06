package com.letscode.moveisbattle.strategy;

import com.letscode.moveisbattle.model.Movie;

/**
 * Interface para estratégias de comparação de filmes.
 * 
 * 📚 PADRÃO DE PROJETO: Strategy Pattern
 * 
 * O que é o Strategy Pattern?
 * É um padrão que permite definir uma família de algoritmos,
 * encapsular cada um deles e torná-los intercambiáveis.
 * 
 * Por que usar aqui?
 * - Facilita adicionar novas formas de comparar filmes sem modificar código existente
 * - Segue o Princípio Aberto/Fechado (Open/Closed Principle)
 * - Torna o código mais testável e flexível
 * 
 * Exemplos de estratégias possíveis:
 * - RatingComparisonStrategy (atual): compara por nota IMDb
 * - PopularityComparisonStrategy: compara por número de votos
 * - RevenueComparisonStrategy: compara por bilheteria
 * - YearComparisonStrategy: compara por ano de lançamento
 * 
 * Para adicionar nova estratégia, basta:
 * 1. Criar uma classe que implementa esta interface
 * 2. Anotar com @Component
 * 3. Implementar o método compare()
 * 4. Usar @Qualifier se houver múltiplas estratégias
 */
public interface MovieComparisonStrategy {
    
    /**
     * Compara dois filmes e retorna o ID do melhor.
     * 
     * @param movie1 primeiro filme a comparar
     * @param movie2 segundo filme a comparar
     * @return ID do filme "melhor", ou "same" se forem iguais
     */
    String compare(Movie movie1, Movie movie2);
}

