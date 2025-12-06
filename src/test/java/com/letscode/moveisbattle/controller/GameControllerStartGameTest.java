package com.letscode.moveisbattle.controller;

import com.letscode.moveisbattle.model.Question;
import com.letscode.moveisbattle.model.UserPrincipal;
import com.letscode.moveisbattle.model.AppUser;
import com.letscode.moveisbattle.service.GameService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class GameControllerStartGameTest {
    /*

    * - Este é um TESTE UNITÁRIO que valida apenas a lógica interna do controller,
    * sem passar por Spring MVC, JSON ou filtros de segurança.

    */

    private GameController controller;

    @Mock
    private GameService gameService;

    @BeforeEach
    public void setup() {
        controller = new GameController(gameService);
    }

    @Test
    public void deveIniciarUmJogoComSucesso() {

        // --- 1) Criar mocks ---
        AppUser user = new AppUser();
        user.setId(42L);
        UserPrincipal principal = new UserPrincipal(user);

        Authentication authentication = mock(Authentication.class, RETURNS_DEEP_STUBS);
        when(authentication.getPrincipal()).thenReturn(principal);

        SecurityContext securityContext = mock(SecurityContext.class);
        when(securityContext.getAuthentication()).thenReturn(authentication);

        // --- 2) INJETAR manualmente no SecurityContextHolder ---
        SecurityContextHolder.setContext(securityContext);

        // --- 3) Mock do serviço ---
        when(gameService.startGame(42L))
                .thenReturn(ResponseEntity.ok(new Question()));

        // --- 4) Executar ---
        controller.startGame();

        // --- 5) Verificar ---
        verify(gameService, times(1)).startGame(42L);

        // ⚠ IMPORTANTE: limpar o contexto!
        SecurityContextHolder.clearContext();
    }
}
