package com.letscode.moveisbattle.service.impl;

import com.letscode.moveisbattle.model.Movie;
import com.letscode.moveisbattle.repository.MovieRepository;
import com.letscode.moveisbattle.service.MovieService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * Implementação do serviço de filmes.
 * 
 * Esta classe implementa a lógica de negócio para gerenciar filmes.
 * Age como intermediária entre controllers/outros services e o repository.
 * 
 * Responsabilidade principal:
 * - Buscar filmes com validação
 * 
 * Importante: Este serviço retorna o objeto Movie COMPLETO, incluindo a nota.
 * A nota nunca deve ser enviada diretamente ao jogador! Para isso, use MovieDTO.
 */
@Service  // Indica que esta classe é um serviço gerenciado pelo Spring
@RequiredArgsConstructor  // Lombok cria um construtor apenas com campos final (injeção de dependência)
public class MovieServiceImpl implements MovieService {

    // Repositório para acessar filmes no banco de dados
    private final MovieRepository movieRepository;

    /**
     * Busca um filme pelo ID com validação.
     * 
     * O que acontece:
     * 1. Tenta buscar o filme no banco de dados
     * 2. Se não encontrar, lança uma exceção
     * 3. Se encontrar, retorna o filme completo (com nota)
     * 
     * Esta nota é usada internamente para validar palpites,
     * mas NUNCA deve ser enviada ao jogador!
     * 
     * @param id ID do filme a buscar
     * @return Movie completo (incluindo nota)
     * @throws IllegalStateException se o filme não existir
     */
    @Override
    public Movie getMovie(String id) {
        // Busca o filme no banco de dados
        Optional<Movie> movieOptional = movieRepository.findById(id); // simular uma resposta da base

        // Validação: verifica se o filme existe
        if (movieOptional.isEmpty()) {
            throw new IllegalStateException("Movie id " + id + " is invalid");
        }

        // Retorna o filme encontrado
        return movieOptional.get();
    }
}
