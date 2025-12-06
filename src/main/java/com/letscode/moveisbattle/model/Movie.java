package com.letscode.moveisbattle.model;

import lombok.*;

import javax.persistence.Entity;
import javax.persistence.Id;

/**
 * Entidade que representa um filme ou série no banco de dados.
 * 
 * Armazena as informações essenciais para o jogo:
 * - Título: para mostrar ao jogador
 * - Código IMDb: identificação única no IMDb
 * - Nota (rating): usada para determinar as respostas corretas
 * 
 * Importante: A nota NÃO é enviada ao jogador durante o jogo!
 * Ela é mantida em segredo no backend e só usada para validar os palpites.
 */
@Getter  // Lombok cria automaticamente os métodos get para todos os campos
@NoArgsConstructor  // Lombok cria um construtor sem parâmetros (necessário para JPA)
@Entity  // Indica que esta classe é uma tabela no banco de dados
public class Movie {
    
    // ID interno do banco de dados
    // Nota: ID é String definido manualmente (não auto-gerado)
    // Os IDs são definidos no DataLoader como "1", "2", "3", etc.
    @Id
    private String id;
    
    // Código único do IMDb (ex: tt1234567)
    private String imdbId;
    
    // Título do filme ou série
    private String title;
    
    // Nota do IMDb (de 0 a 10)
    // Este valor é secreto e não deve ser enviado ao jogador!
    private Double rating;

    /**
     * Construtor para criar um novo filme.
     * 
     * @param id ID interno
     * @param imdbId código do IMDb
     * @param title título do filme/série
     * @param rating nota do IMDb
     */
    public Movie(String id, String imdbId, String title, Double rating) {
        this.id = id;
        this.imdbId = imdbId;
        this.title = title;
        this.rating = rating;
    }
}
