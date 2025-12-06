package com.letscode.moveisbattle.controller;

import com.letscode.moveisbattle.model.UserStatus;
import com.letscode.moveisbattle.service.UserStatusService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controlador REST para consulta de status e ranking dos usuários.
 * 
 * Permite visualizar:
 * - Pontuação total dos jogadores
 * - Número de vitórias e derrotas
 * - Ranking dos melhores jogadores
 * 
 * Útil para exibir tabelas de classificação e estatísticas!
 */
@RestController  // Indica que esta classe é um controller REST
@AllArgsConstructor  // Lombok cria um construtor com todos os campos
@RequestMapping(value = "/api/users")  // Define o caminho base: /api/users
@Tag(name = "User Status", description = "API de status e ranking de usuários")  // Documenta no Swagger
@CrossOrigin(origins = "*")  // Permite requisições de qualquer origem (CORS)
public class UserStatusController {

    // Serviço que contém a lógica de status dos usuários
    private final UserStatusService userStatusService;

    /**
     * Retorna o ranking dos melhores jogadores.
     * 
     * Rota: GET /api/users/ranking/{rankingSize}
     * 
     * O que acontece:
     * 1. Busca todos os usuários no banco
     * 2. Ordena por pontuação (maior para menor)
     * 3. Retorna apenas o número de jogadores solicitado
     * 
     * Exemplo: GET /api/users/ranking/10 -> Top 10 jogadores
     * 
     * @param rankingSize quantidade de jogadores a retornar (ex: top 10, top 20)
     * @return lista ordenada com os melhores jogadores e suas estatísticas
     */
    @GetMapping("/ranking/{rankingSize}")
    @Operation(summary = "Buscar um determinado ranking por jogadores")
    public List<UserStatus> getRanking(@PathVariable Integer rankingSize) {
        return userStatusService.getUserStatusRanking(rankingSize);
    }
}
