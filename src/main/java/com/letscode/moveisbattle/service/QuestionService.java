package com.letscode.moveisbattle.service;

import com.letscode.moveisbattle.model.Game;
import com.letscode.moveisbattle.model.Question;

/**
 * Interface de serviço para gerenciar perguntas do jogo.
 * 
 * Responsabilidade:
 * - Gerar novas perguntas (pares de filmes)
 * 
 * Este serviço é essencial para:
 * - Criar combinações aleatórias de filmes
 * - Evitar repetir perguntas no mesmo jogo
 * - Garantir que cada pergunta seja única e válida
 */
public interface QuestionService {
    
    /**
     * Gera uma nova pergunta para o jogo.
     * 
     * O que acontece:
     * 1. Busca todos os filmes disponíveis
     * 2. Seleciona 2 filmes aleatórios
     * 3. Verifica se essa combinação já foi usada neste jogo
     * 4. Se já foi usada, tenta outra combinação
     * 5. Converte os filmes para MovieDTO (sem revelar as notas)
     * 6. Cria e retorna o objeto Question
     * 
     * @param game jogo atual (usado para verificar perguntas anteriores)
     * @return nova pergunta com 2 filmes diferentes
     */
    Question generateQuestion(Game game);
}
