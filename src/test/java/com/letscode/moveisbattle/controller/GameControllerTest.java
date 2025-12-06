package com.letscode.moveisbattle.controller;

import com.letscode.moveisbattle.model.request.GuessRequest;
import com.letscode.moveisbattle.service.GameService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
public class GameControllerTest {

    private GameController gameController;

    @Mock
    private GameService gameService;

    @BeforeEach
    public void setup() {
        gameController = new GameController(gameService);
    }

    @Test
    public void deveFazerUmPalpiteComSucesso() {
        GuessRequest guessRequest = new GuessRequest(
                "1",           // ID do jogo
                "1",        // ID do primeiro filme
                "2",        // ID do segundo filme
                "1"         // Palpite do jogador
        );

        gameController.guess(guessRequest);

        // similar a um assert
        // vai verificar quantas vezes um metodo foi invocado
        verify(gameService, times(1)).guess(guessRequest);
    }

    @Test
    public void naoDeveAceitarUmPalpiteInvalido() {
        GuessRequest invalidGuessRequest = new GuessRequest(
                "1",           // ID do jogo
                "asda",        // ID do primeiro filme
                "asd",         // ID do segundo filme
                "1"            // Palpite do jogador
        );

        gameController.guess(invalidGuessRequest);

        // similar a um assert
        // vai verificar quantas vezes um metodo foi invocado
        verify(gameService, times(0)).guess(invalidGuessRequest);
    }

}
