package com.letscode.moveisbattle;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Classe principal da aplicação MoviesBattle.
 * 
 * Esta é a porta de entrada da nossa aplicação. Quando você executa o programa,
 * é aqui que tudo começa!
 */
@SpringBootApplication  // Esta anotação indica que esta é uma aplicação Spring Boot completa
public class MoveisbattleApplication {
    
    /**
     * Método principal que inicia a aplicação.
     * 
     * O Spring Boot irá:
     * 1. Configurar automaticamente a aplicação
     * 2. Iniciar o servidor web embutido
     * 3. Carregar todos os componentes necessários (controllers, services, repositories)
     * 
     * @param args argumentos da linha de comando (opcional)
     */
    public static void main(String[] args) {
        // Inicia a aplicação Spring Boot
        SpringApplication.run(MoveisbattleApplication.class, args);
    }
}
