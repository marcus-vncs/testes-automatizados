package com.letscode.moveisbattle.service;

import com.letscode.moveisbattle.model.Movie;

/**
 * Interface de serviço para gerenciar filmes.
 * 
 * Responsabilidade:
 * - Buscar informações de filmes no banco de dados
 * 
 * Este serviço é usado principalmente para:
 * - Recuperar dados completos de filmes (incluindo nota)
 * - Validar se um filme existe
 * - Comparar notas entre filmes durante o jogo
 */
public interface MovieService {
    
    /**
     * Busca um filme pelo ID.
     * 
     * Retorna o objeto Movie completo, incluindo a nota (rating).
     * Esta nota é usada para validar os palpites dos jogadores.
     * 
     * @param id ID do filme
     * @return objeto Movie completo
     */
    Movie getMovie(String id);
}
