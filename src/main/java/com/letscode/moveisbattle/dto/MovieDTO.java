package com.letscode.moveisbattle.dto;

import com.letscode.moveisbattle.model.Movie;
import lombok.*;

/**
 * DTO (Data Transfer Object) para transferência de dados de filmes.
 * 
 * DTOs são usados para transferir dados entre diferentes camadas da aplicação,
 * especialmente quando queremos enviar apenas algumas informações e não o objeto completo.
 * 
 * Neste caso, o MovieDTO esconde a nota do filme (rating) do usuário,
 * mostrando apenas: ID, código IMDb e título.
 * Isso evita que o jogador veja a resposta antes de fazer seu palpite!
 */
@Getter  // Lombok cria automaticamente os métodos get para todos os campos
@AllArgsConstructor  // Lombok cria um construtor com todos os parâmetros
@EqualsAndHashCode  // Lombok cria os métodos equals() e hashCode() automaticamente
@Builder  // Lombok permite criar objetos usando o padrão Builder: MovieDTO.builder().id("1").build()
public class MovieDTO {
    
    // ID interno do banco de dados
    private String id;
    
    // Código do filme no IMDb (ex: tt1234567)
    private String imdbId;
    
    // Título do filme ou série
    private String title;

    /**
     * Converte um Movie (entidade do banco) para MovieDTO (dados para o usuário).
     * 
     * Note que a nota (rating) do filme NÃO é incluída no DTO,
     * mantendo o desafio do jogo!
     * 
     * @param movie objeto Movie completo do banco de dados
     * @return MovieDTO com apenas as informações básicas (sem a nota)
     */
    public static MovieDTO fromDomain(Movie movie) {
        return MovieDTO.builder()
                .id(movie.getId())
                .imdbId(movie.getImdbId())
                .title(movie.getTitle())
                .build();
    }
}
