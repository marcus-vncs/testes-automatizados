package com.letscode.moveisbattle.service;

/**
 * Interface principal de serviço do jogo.
 * 
 * Esta interface combina duas responsabilidades menores:
 * - GameLifecycleService: iniciar e encerrar jogos
 * - GameplayService: processar palpites durante o jogo
 * 
 * Vantagens desta abordagem:
 * - Segue o Princípio da Segregação de Interface (ISP)
 * - Permite que outras partes do código usem apenas o que precisam
 * - Facilita testes (pode mockar apenas uma interface específica)
 * - Mantém o código organizado e desacoplado
 * 
 * Exemplo de uso:
 * - Controller usa GameService (precisa de tudo)
 * - Um serviço interno pode usar apenas GameLifecycleService
 */
public interface GameService extends GameLifecycleService, GameplayService {
    // Esta interface não adiciona novos métodos
    // Apenas combina as duas interfaces menores
    // Isso segue o Princípio da Segregação de Interface (ISP)
}
