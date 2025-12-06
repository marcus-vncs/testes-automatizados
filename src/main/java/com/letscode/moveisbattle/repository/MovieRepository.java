package com.letscode.moveisbattle.repository;

import com.letscode.moveisbattle.model.Movie;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Repositório para acesso aos dados de filmes.
 * 
 * Responsável por:
 * - Buscar filmes do banco de dados
 * - Salvar novos filmes
 * - Listar todos os filmes disponíveis
 * 
 * Herda de JpaRepository, que fornece automaticamente métodos como:
 * - findAll() - buscar todos os filmes (usado para gerar perguntas)
 * - findById() - buscar filme por ID
 * - save() - salvar novo filme
 * - delete() - remover filme
 * 
 * Como não precisamos de buscas específicas (por nota, por título, etc),
 * este repositório fica vazio, usando apenas os métodos herdados.
 */
@Repository  // Indica que esta interface é um repositório do Spring
public interface MovieRepository extends JpaRepository<Movie, String> {
    // Não precisa de métodos customizados!
    // Os métodos herdados de JpaRepository já são suficientes.
}
