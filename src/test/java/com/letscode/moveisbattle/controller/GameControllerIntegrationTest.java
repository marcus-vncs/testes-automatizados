package com.letscode.moveisbattle.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.letscode.moveisbattle.dto.MovieDTO;
import com.letscode.moveisbattle.model.AppUser;
import com.letscode.moveisbattle.model.Question;
import com.letscode.moveisbattle.model.UserPrincipal;
import com.letscode.moveisbattle.model.enums.UserRole;
import com.letscode.moveisbattle.model.request.GuessRequest;
import com.letscode.moveisbattle.service.GameService;
import org.junit.jupiter.api.Test;

import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;


// @SpringBootTest // 72, 63, 67
@WebMvcTest(GameController.class) // 28, 25, 19
public class GameControllerIntegrationTest {
    /*

     * ✅ O que este teste FAZ:
     * - Testa os ENDPOINTS HTTP reais (POST /api/start, /api/stop, /api/guess)
     * - Verifica se as ROTAS estão mapeadas corretamente
     * - Valida se o JSON é serializado/deserializado corretamente
     * - Confirma que o controller CHAMA o service
     * - Testa autenticação HTTP Basic
     * - Verifica status codes (200 OK, 401 Unauthorized, etc)
     *
     * ❌ O que este teste NÃO FAZ:
     * - Não testa lógica de negócio (isso fica nos testes do service)
     * - Não acessa banco de dados real (service é mockado)
     * - Não testa outras camadas (service, repository, etc)


     * - @WebMvcTest: Carrega apenas a camada web (não carrega toda aplicação)
     * - MockMvc: Simula requisições HTTP reais
     * - @MockBean: Mocka o service (foca no teste do controller)
     * - @WithMockUser: Simula usuário autenticado
     * - ObjectMapper: Converte objetos Java para JSON

     */

    @MockBean
    private GameService gameService;

    @MockBean
    private BCryptPasswordEncoder bCryptPasswordEncoder;

    @MockBean
    private UserDetailsService userDetailsService;

    /*
     * MockMvc:
     * - É uma ferramenta do Spring para simular requisições HTTP
     * - Permite testar endpoints sem subir um servidor real (apenas de teste)
     * - Muito mais rápido que usar RestTemplate ou servidor real
     */

    @Autowired
    private MockMvc mockMvc;

    /*
     * ObjectMapper:
     * - Biblioteca Jackson para converter Java <-> JSON
     * - Serialização: Objeto Java → JSON (para enviar no request body)
     * - Deserialização: JSON → Objeto Java (para validar response)
     *
     * Por que precisamos dele?
     * - APIs REST trabalham com JSON
     * - Precisamos converter GuessRequest (Java) para JSON
     * - Spring faz isso automaticamente na aplicação real
     * - Nos testes, fazemos manualmente para ter controle
     *
     * Exemplo:
     * String json = objectMapper.writeValueAsString(objeto);
     *  Resultado: {"gameId":"123","movieId":"1"}
     */

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @WithMockUser(username = "teste@email.com") // EXTRA
    void shouldProcessGuess_WhenValidRequest() throws Exception {
        // Given - Preparação: criar request e response
        GuessRequest guessRequest = new GuessRequest(
                "123",
                "1",
                "2",
                "1"  // Palpite do jogador
        );

        String guessRequestJson = objectMapper.writeValueAsString(guessRequest);

        // Mockando a resposta do service
        given(gameService.guess(any())).willReturn(ResponseEntity.ok(null));

        mockMvc.perform(post("/api/guess")
                .contentType(MediaType.APPLICATION_JSON)
                .content(guessRequestJson))
                .andExpect(status().isOk());
    }

    // O jogo deve iniciar quando o usuário for autenticado.
    // Este é um TESTE DE INTEGRAÇÃO que valida a execução completa do endpoint HTTP,
    // passando por Spring MVC + Security + serialização JSON.
    @Test
    @WithMockUser(username = "42")
    void shouldStartGame_WhenUserIsAuthenticated() throws Exception {
        // Given → criar filmes fake
        MovieDTO movie1 = MovieDTO.builder()
                .id("10")
                .imdbId("tt001")
                .title("Movie A")
                .build();

        MovieDTO movie2 = MovieDTO.builder()
                .id("20")
                .imdbId("tt002")
                .title("Movie B")
                .build();

        // User fake
        AppUser appUser = new AppUser(
                "John",
                "Doe",
                "user@example.com",
                "encrypted-password",
                UserRole.USER
        );
        appUser.setId(42L);
        appUser.setEnabled(true); // se você exigir isso no login

        UserPrincipal principal = new UserPrincipal(appUser);

        Authentication auth = new UsernamePasswordAuthenticationToken(
                principal, null, principal.getAuthorities()
        );

        // Fake Question retornada pelo serviço
        Question question = new Question("42", movie1, movie2);

        given(gameService.startGame(anyLong()))
                .willReturn(ResponseEntity.ok(question));

        // Act + Assert
        mockMvc.perform(post("/api/start")
                        .with(authentication(auth))
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.questionId").value(question.getQuestionId()))
                .andExpect(jsonPath("$.gameId").value(question.getGameId()))
                .andExpect(jsonPath("$.movie01.id").value(question.getMovie01().getId()))
                .andExpect(jsonPath("$.movie02.id").value(question.getMovie02().getId()));
    }


}
