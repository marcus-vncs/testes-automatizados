package com.letscode.moveisbattle.repository;

import com.letscode.moveisbattle.model.Game;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Repositório para acesso aos dados de jogos.
 * 
 * Responsável por:
 * - Salvar novos jogos
 * - Buscar jogos existentes
 * - Atualizar status dos jogos
 * - Registrar pontuações
 * 
 * Herda de JpaRepository, que fornece automaticamente métodos como:
 * - save() - salvar/atualizar jogo
 * - findById() - buscar jogo por ID
 * - delete() - remover jogo
 * - findAll() - buscar todos os jogos
 * 
 * Como não precisamos de queries customizadas, este repositório
 * fica vazio, usando apenas os métodos herdados.
 */
@Repository  // Indica que esta interface é um repositório do Spring
public interface GameRepository extends JpaRepository<Game, String> {
    // Não precisa de métodos customizados!
    // Os métodos herdados de JpaRepository já são suficientes.
}
