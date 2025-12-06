package com.letscode.moveisbattle.controller;

import com.letscode.moveisbattle.model.Question;
import com.letscode.moveisbattle.model.UserPrincipal;
import com.letscode.moveisbattle.model.request.GuessRequest;
import com.letscode.moveisbattle.model.response.ResultResponse;
import com.letscode.moveisbattle.service.GameService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

/**
 * Controlador REST para operações do jogo.
 * 
 * Este controlador é responsável por receber as requisições HTTP relacionadas
 * ao jogo e delegar o processamento para o serviço apropriado.
 * 
 * Segue o Princípio da Responsabilidade Única (SRP):
 * - Apenas recebe requisições e envia respostas HTTP
 * - Não contém lógica de negócio (isso fica nos services)
 * - Não acessa diretamente o banco de dados
 */
@RestController  // Indica que esta classe é um controller REST
@AllArgsConstructor  // Lombok cria um construtor com todos os campos
@RequestMapping(path = "/api")  // Define o caminho base das rotas (/api/...)
@Tag(name = "Games", description = "API de gerenciamento de jogos")  // Documenta no Swagger
@CrossOrigin(origins = "*")  // Permite requisições de qualquer origem (CORS)
public class GameController {
    
    // Serviço que contém a lógica de negócio do jogo
    private final GameService gameService;

    /**
     * Inicia uma nova partida para o usuário logado.
     * 
     * Rota: POST /api/start
     * 
     * O que acontece:
     * 1. Identifica qual usuário está logado
     * 2. Cria um novo jogo para esse usuário
     * 3. Retorna a primeira pergunta (par de filmes)
     * 
     * @return ResponseEntity com a primeira pergunta do jogo
     */
    @PostMapping("/start")
    @Operation(summary = "Iniciar um novo jogo")
    public ResponseEntity<Question> startGame() {
        // Obtém o usuário que está logado no momento
        UserPrincipal principal = (UserPrincipal) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        Long userId = principal.getAppUser().getId();

        // mais logica a ser validada

        // Delega para o serviço criar o jogo e retornar a primeira pergunta
        return gameService.startGame(userId);
    }

    /**
     * Encerra uma partida em andamento.
     * 
     * Rota: POST /api/stop/game/{gameId}
     * 
     * O que acontece:
     * 1. Verifica se o jogo pertence ao usuário logado
     * 2. Finaliza o jogo
     * 3. Calcula a pontuação final
     * 4. Atualiza o ranking do jogador
     * 
     * @param gameId ID do jogo a ser encerrado
     * @return ResponseEntity com o resultado final (pontos, acertos, erros)
     */
    @PostMapping("/stop/game/{gameId}")
    @Operation(summary = "Encerrar um jogo")
    public ResponseEntity<ResultResponse> stopGame(@PathVariable String gameId) {
        // Obtém o usuário que está logado no momento
        UserPrincipal principal = (UserPrincipal) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        Long userId = principal.getAppUser().getId();
        
        // Delega para o serviço encerrar o jogo e calcular resultado
        return gameService.stopGame(userId, gameId);
    }

    /**
     * Registra o palpite do usuário em uma pergunta.
     * 
     * Rota: POST /api/guess
     * 
     * O que acontece:
     * 1. Recebe o palpite do usuário (qual filme tem maior nota)
     * 2. Verifica se o palpite está correto
     * 3. Atualiza a pontuação
     * 4. Retorna o resultado e a próxima pergunta
     * 
     * @param guessRequest objeto contendo o ID do jogo e o filme escolhido
     * @return ResponseEntity com o resultado do palpite e próxima pergunta
     */
    @PostMapping ("/guess")
    @Operation(summary = "Dar um palpite em um determinado jogo")
    public ResponseEntity<ResultResponse> guess(@RequestBody GuessRequest guessRequest) {
        // Delega para o serviço processar o palpite

        try {
            Integer.parseInt(guessRequest.getMovie01());
            Integer.parseInt(guessRequest.getMovie02());
        } catch (NumberFormatException e) {
            return null;
        }

        return gameService.guess(guessRequest);
    }
}
