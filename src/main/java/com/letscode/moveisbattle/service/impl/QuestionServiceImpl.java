package com.letscode.moveisbattle.service.impl;

import com.letscode.moveisbattle.dto.MovieDTO;
import com.letscode.moveisbattle.model.Game;
import com.letscode.moveisbattle.model.Movie;
import com.letscode.moveisbattle.model.Question;
import com.letscode.moveisbattle.service.MovieService;
import com.letscode.moveisbattle.service.QuestionService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Random;

/**
 * Implementação do serviço de geração de perguntas.
 * 
 * Esta classe é responsável por criar perguntas aleatórias para o jogo,
 * garantindo que não haja repetição de pares de filmes no mesmo jogo.
 * 
 * Responsabilidades:
 * - Gerar pares aleatórios de filmes
 * - Evitar repetir combinações no mesmo jogo
 * - Proteger contra loops infinitos (máximo de tentativas)
 * - Converter filmes para DTO (escondendo as notas)
 * 
 * Lógica de geração:
 * 1. Sorteia 2 filmes diferentes
 * 2. Verifica se esse par já foi usado (em qualquer ordem)
 * 3. Se não foi usado, retorna a pergunta
 * 4. Se já foi usado, tenta outro par (até 100 tentativas)
 * 5. Se esgotar tentativas, lança exceção
 */
@Service  // Indica que esta classe é um serviço gerenciado pelo Spring
public class QuestionServiceImpl implements QuestionService {

    // Serviço para buscar filmes no banco
    private final MovieService movieService;
    
    // Gerador de números aleatórios para sortear filmes
    private final Random random;
    
    // Máximo de tentativas para encontrar um par válido
    // Com 10 filmes temos 45 combinações possíveis: C(10,2) = 10!/(2!*8!) = 45
    // 100 tentativas é mais que suficiente para cobrir todas as combinações
    private static final int MAX_ATTEMPTS = 100;
    
    // Total de filmes disponíveis no banco
    private static final int TOTAL_MOVIES = 10;

    /**
     * Construtor com injeção de dependências.
     * 
     * @param movieService serviço de filmes para buscar dados
     */
    public QuestionServiceImpl(MovieService movieService) {
        this.movieService = movieService;
        this.random = new Random();
    }

    /**
     * Gera uma nova pergunta para o jogo.
     * 
     * Algoritmo:
     * 1. Busca lista de perguntas já feitas neste jogo
     * 2. Repete até MAX_ATTEMPTS vezes:
     *    a) Sorteia 2 filmes diferentes
     *    b) Cria hashes para ambas as ordens (filme1+filme2 e filme2+filme1)
     *    c) Verifica se algum hash já existe no histórico
     *    d) Se não existir, encontrou um par válido!
     * 3. Busca os filmes completos no banco
     * 4. Converte para DTO (escondendo as notas)
     * 5. Retorna a pergunta
     * 
     * @param game jogo atual (para verificar histórico de perguntas)
     * @return nova pergunta com 2 filmes diferentes e não repetidos
     * @throws IllegalStateException se todas as combinações já foram usadas
     */
    @Override
    public Question generateQuestion(Game game) {
        int attempts = 0;  // Contador de tentativas
        Integer m1;  // ID do primeiro filme
        Integer m2;  // ID do segundo filme
        String questionHash01;  // Hash da ordem: filme1 + filme2
        String questionHash02;  // Hash da ordem: filme2 + filme1
        
        // Obtém lista de perguntas já feitas neste jogo
        List<String> previousQuestions = game.getPreviousQuestions();

        // Tenta encontrar um par válido (não repetido)
        while (attempts < MAX_ATTEMPTS) {
            attempts++;
            
            // Sorteia dois filmes diferentes
            // random.nextInt(10) gera 0-9, então +1 vira 1-10
            do {
                m1 = random.nextInt(TOTAL_MOVIES) + 1;  // 1 a 10
                m2 = random.nextInt(TOTAL_MOVIES) + 1;  // 1 a 10
            } while (m1.equals(m2));  // Garante que são diferentes
            
            // Cria hashes para verificar se já foi usado
            // Exemplo: gameId "abc123" + filme 1 + filme 2 = "abc12312"
            // Precisamos checar ambas as ordens, pois "filme1 vs filme2"
            // é a mesma pergunta que "filme2 vs filme1"
            questionHash01 = game.getId() + m1 + m2;
            questionHash02 = game.getId() + m2 + m1;

            // Verifica se este par já foi usado (em qualquer ordem)
            if (!previousQuestions.contains(questionHash01) && 
                !previousQuestions.contains(questionHash02)) {
                
                // Par válido encontrado! Não foi usado antes.
                
                // Busca os filmes completos no banco
                Movie movie01 = movieService.getMovie(String.valueOf(m1)); // mock
                Movie movie02 = movieService.getMovie(String.valueOf(m2)); // mock

                // Cria e retorna a pergunta
                // Converte para DTO para ESCONDER a nota dos filmes
                return new Question(
                    game.getId(), 
                    MovieDTO.fromDomain(movie01),  // Filme sem a nota
                    MovieDTO.fromDomain(movie02)   // Filme sem a nota
                );
            }
            // Se chegou aqui, esse par já foi usado. Tenta outro na próxima iteração.
        }

        // Se chegou aqui, esgotou as tentativas sem encontrar par válido
        // Isso significa que provavelmente todas as combinações foram usadas
        throw new IllegalStateException(
            "Não há mais combinações de filmes disponíveis para este jogo! " +
            "Total de questões respondidas: " + previousQuestions.size()
        );
    }
}
