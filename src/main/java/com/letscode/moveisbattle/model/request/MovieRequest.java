package com.letscode.moveisbattle.model.request;

import lombok.*;

/**
 * Classe que representa a requisição de dados de um filme da API do IMDb.
 * 
 * Esta classe mapeia a resposta da API externa do IMDb (OMDb API).
 * Contém as informações principais de um filme/série:
 * - Código IMDb
 * - Título
 * - Ano de lançamento
 * - Nota IMDb
 * - Gênero
 * - Tipo (filme, série, episódio)
 * 
 * Nota: Esta classe pode ser usada se houver integração futura com a API do IMDb
 * para buscar filmes automaticamente ao invés de cadastrar manualmente.
 */
@Getter  // Lombok cria automaticamente os métodos get
public class MovieRequest {
    
    // Código único do filme no IMDb (ex: tt1234567)
    private String imdbID;
    
    // Título do filme ou série
    private String title;
    
    // Ano de lançamento
    private Integer year;
    
    // Nota do IMDb (0.0 a 10.0)
    private Double imdbRating;
    
    // Gênero (ex: "Action, Drama")
    private String genre;
    
    // Tipo: "movie" (filme), "series" (série), "episode" (episódio)
    private String type;
}
