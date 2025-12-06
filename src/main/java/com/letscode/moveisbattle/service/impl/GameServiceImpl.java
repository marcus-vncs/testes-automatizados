package com.letscode.moveisbattle.service.impl;

import com.letscode.moveisbattle.model.*;
import com.letscode.moveisbattle.model.request.GuessRequest;
import com.letscode.moveisbattle.model.response.ResultResponse;
import com.letscode.moveisbattle.repository.GameRepository;
import com.letscode.moveisbattle.service.GameService;
import com.letscode.moveisbattle.service.MovieService;
import com.letscode.moveisbattle.service.QuestionService;
import com.letscode.moveisbattle.service.UserStatusService;
import com.letscode.moveisbattle.strategy.MovieComparisonStrategy;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * Implementação do serviço principal de jogo.
 * 
 * Esta classe orquestra toda a lógica do jogo, incluindo:
 * - Iniciar novos jogos
 * - Processar palpites
 * - Validar respostas
 * - Atualizar pontuações
 * - Encerrar jogos
 * 
 * Segue os princípios SOLID:
 * - Responsabilidade Única: Foca apenas na lógica do jogo
 * - Aberto/Fechado: Usa padrão Strategy para comparação de filmes
 * - Substituição de Liskov: Pode substituir a interface GameService
 * - Segregação de Interface: Implementa interfaces focadas
 * - Inversão de Dependência: Depende de abstrações, não implementações
 */
@Service  // Indica que esta classe é um serviço gerenciado pelo Spring
@AllArgsConstructor  // Lombok cria um construtor com todos os campos
public class GameServiceImpl implements GameService {

    // Repositório para salvar/buscar jogos
    private final GameRepository gameRepository;
    
    // Serviço para buscar filmes completos (com notas)
    private final MovieService movieService;
    
    // Serviço para gerar novas perguntas
    private final QuestionService questionService;
    
    // Serviço para atualizar estatísticas dos jogadores
    private final UserStatusService userStatusService;
    
    // Estratégia de comparação de filmes (padrão Strategy - facilita mudanças)
    private final MovieComparisonStrategy comparisonStrategy;

    /**
     * Inicia um novo jogo para o usuário.
     * 
     * Fluxo:
     * 1. Cria um novo jogo no banco
     * 2. Gera a primeira pergunta
     * 3. Registra a pergunta no histórico do jogo
     * 4. Retorna a pergunta ao jogador
     * 
     * @param userId ID do usuário que está iniciando o jogo
     * @return ResponseEntity com a primeira pergunta
     */
    @Override
    public ResponseEntity<Question> startGame(Long userId) {
        // Cria um novo jogo para o usuário
        Game game = new Game(userId);
        game = saveGame(game);

        // Gera a primeira pergunta
        Question question = questionService.generateQuestion(game);
        
        // Registra a pergunta no histórico do jogo
        game.setLastQuestion(question.getQuestionId());
        saveGame(game);

        return ResponseEntity.ok(question);
    }

    /**
     * Encerra um jogo em andamento.
     * 
     * Fluxo:
     * 1. Busca o jogo e o status do usuário
     * 2. Valida se o jogo pertence ao usuário (segurança)
     * 3. Marca o jogo como finalizado
     * 4. Atualiza as estatísticas do jogador
     * 5. Retorna o resultado final
     * 
     * @param userId ID do usuário
     * @param gameId ID do jogo a encerrar
     * @return ResponseEntity com resultado final (pontos, status)
     */
    @Override
    public ResponseEntity<ResultResponse> stopGame(Long userId, String gameId) {
        // Busca o jogo e o status do usuário
        Optional<Game> gameOptional = getGame(gameId);
        Optional<UserStatus> userStatusOptional = userStatusService.getUserStatus(userId);

        // Validação: jogo existe?
        if (gameOptional.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        // Validação: usuário existe?
        if (userStatusOptional.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        Game game = gameOptional.get();
        UserStatus userStatus = userStatusOptional.get();

        // VALIDAÇÃO DE SEGURANÇA: Verifica se o jogo pertence ao usuário
        // Impede que um usuário encerre o jogo de outro
        if (!game.getUserId().equals(userId)) {
            ResultResponse errorResult = new ResultResponse();
            errorResult.setGameStatus("You cannot stop a game that doesn't belong to you!");
            errorResult.setGameId(gameId);
            return ResponseEntity.status(403).body(errorResult);  // 403 Forbidden
        }

        // Validação: jogo ainda está ativo?
        if (!game.isValidGame()) {
            return ResponseEntity.ok(new ResultResponse(
                    game.getRightAnswers(),
                    "Ooops! Your game is invalid to stop!",
                    game.getId()));
        }

        // Marca o jogo como finalizado
        game.setValidGame(false);
        
        // Atualiza as estatísticas do jogador
        // Isso recalcula: total de acertos/erros, taxa de acerto e score
        userStatus.setGameAnswersStatus(game.getRightAnswers(), game.getWrongAnswers());

        // Salva as alterações
        saveGame(game);
        userStatusService.saveUserStatus(userStatus);

        // Prepara resposta com resultado final
        ResultResponse resultResponse = new ResultResponse(
                game.getRightAnswers(),
                "Game Over!",
                game.getLastQuestionId(),
                game.getId());

        return ResponseEntity.ok(resultResponse);
    }

    /**
     * Salva um jogo no banco de dados.
     * 
     * Método privado para uso interno (encapsulamento).
     * 
     * @param game jogo a ser salvo
     * @return jogo salvo (com ID atualizado se for novo)
     */
    private Game saveGame(Game game) {
        return gameRepository.save(game);
    }

    /**
     * Busca um jogo pelo ID.
     * 
     * Método privado para uso interno (encapsulamento).
     * 
     * @param id ID do jogo
     * @return Optional com o jogo, ou vazio se não existir
     */
    private Optional<Game> getGame(String id) {
        return gameRepository.findById(id);
    }

    /**
     * Processa o palpite do jogador.
     * 
     * Este é o método mais complexo do jogo. Ele:
     * 1. Valida se o jogo existe e está ativo
     * 2. Busca os filmes da pergunta
     * 3. Valida se a pergunta é a atual do jogo
     * 4. Compara as notas dos filmes
     * 5. Verifica se o jogador acertou ou errou
     * 6. Atualiza pontuação
     * 7. Verifica regra dos 3 erros
     * 8. Gera próxima pergunta
     * 
     * @param guessRequest requisição com ID do jogo, filmes e palpite
     * @return ResponseEntity com resultado e próxima pergunta
     */
    @Override
    public ResponseEntity<ResultResponse> guess(GuessRequest guessRequest) {
        // Busca o jogo no banco
        Optional<Game> gameOptional = getGame(guessRequest.getGameId());
        ResultResponse result = new ResultResponse();
        result.setGameId(guessRequest.getGameId());

        // Validação: jogo existe?
        if (gameOptional.isEmpty()) {
            result.setGameStatus("Game not found");
            return ResponseEntity.status(404).body(result);
        }

        // Busca os filmes completos (com notas) no banco
        Movie movie01 = movieService.getMovie(guessRequest.getMovie01());
        Movie movie02 = movieService.getMovie(guessRequest.getMovie02());

        Game game = gameOptional.get();

        // Validação: jogo ainda está ativo?
        if (!game.isValidGame()) {
            result.setGameStatus("That game is not valid!");
            return ResponseEntity.unprocessableEntity().body(result);
        }

        // Valida se essa pergunta é realmente a última pergunta do jogo
        // Evita que o jogador responda perguntas antigas
        String questionHash = game.getId() + movie01.getId() + movie02.getId();

        if (!questionHash.equals(game.getLastQuestionId())) {
            result.setGameStatus("Invalid question for selected game");
            return ResponseEntity.status(400).body(result);
        }

        // Validação: O palpite deve ser um dos dois filmes da questão
        // Evita que o jogador chute IDs aleatórios
        if (!guessRequest.getGuess().equals(movie01.getId()) && 
            !guessRequest.getGuess().equals(movie02.getId())) {
            result.setGameStatus("Invalid guess! You must choose one of the two movies presented.");
            result.setLastGuessResult("Invalid guess");
            return ResponseEntity.status(400).body(result);
        }

        // Usa o padrão Strategy para comparar filmes
        // Isso permite trocar a estratégia de comparação sem modificar este código
        // (Princípio Aberto/Fechado - Open/Closed Principle)
        String bestMovieId = comparisonStrategy.compare(movie01, movie02);

        // Processa a resposta do jogador
        if (bestMovieId.equals(guessRequest.getGuess())) {
            // Caso 1: Jogador acertou! Escolheu o filme com maior nota
            result.setLastGuessResult("You were right!");
            game.setRightAnswers(game.getRightAnswers() + 1);
            
        } else if (bestMovieId.equals("same")) {
            // Caso 2: Empate - filmes têm a mesma nota
            // Qualquer escolha é válida
            if (guessRequest.getGuess().equals(movie01.getId()) || 
                guessRequest.getGuess().equals(movie02.getId())) {
                result.setLastGuessResult("You were right! Both movies have the same rating!");
                game.setRightAnswers(game.getRightAnswers() + 1);
            } else {
                // Jogador chutou um ID inválido (não deveria acontecer devido validação anterior)
                result.setLastGuessResult("Ooops! You were wrong! Invalid guess.");
                game.setWrongAnswers(game.getWrongAnswers() + 1);
                
                // Regra: 3 erros encerra o jogo automaticamente
                if (game.getWrongAnswers() == 3) {
                    return stopGame(game.getUserId(), game.getId());
                }
            }
        } else {
            // Caso 3: Jogador errou - escolheu o filme com nota menor
            result.setLastGuessResult("Ooops! You were wrong!");
            game.setWrongAnswers(game.getWrongAnswers() + 1);

            // Regra: 3 erros encerra o jogo automaticamente
            if (game.getWrongAnswers() == 3) {
                return stopGame(game.getUserId(), game.getId());
            }
        }

        // Atualiza a pontuação na resposta
        result.setPoints(game.getRightAnswers());
        
        // Gera a próxima pergunta
        Question newQuestion = questionService.generateQuestion(game);
        game.setLastQuestion(newQuestion.getQuestionId());
        
        // Salva o jogo atualizado
        saveGame(game);
        
        // Adiciona a próxima pergunta na resposta
        result.setLastQuestion(newQuestion);

        return ResponseEntity.ok(result);
    }

}
