package com.letscode.moveisbattle.model;

import lombok.*;
import org.hibernate.annotations.GenericGenerator;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import java.io.Serializable;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Entidade que representa uma partida do jogo MoviesBattle.
 * 
 * Cada jogo armazena:
 * - Quem está jogando
 * - Pontuação (acertos e erros)
 * - Histórico de perguntas já respondidas
 * - Status de validade do jogo
 * 
 * Regras importantes:
 * - Não pode repetir combinações de filmes
 * - Máximo de 3 erros (após isso o jogo termina automaticamente)
 * - O histórico de perguntas evita repetições
 */
@Getter  // Lombok cria automaticamente os métodos get
@Setter  // Lombok cria automaticamente os métodos set
@EqualsAndHashCode  // Lombok cria os métodos equals() e hashCode()
@NoArgsConstructor  // Lombok cria um construtor sem parâmetros (necessário para JPA)
@Entity  // Indica que esta classe é uma tabela no banco de dados
public class Game implements Serializable {

    // ID único do jogo (gerado automaticamente como UUID)
    @Id
    @GeneratedValue(generator = "UUID")
    @GenericGenerator(
        name = "UUID",
        strategy = "org.hibernate.id.UUIDGenerator"  // Gera IDs como: "a1b2c3d4-e5f6-..."
    )
    private String id;
    
    // ID do usuário que está jogando
    private Long userId;
    
    // Contador de respostas erradas (máximo 3)
    private Integer wrongAnswers = 0;
    
    // Contador de respostas corretas
    private Integer rightAnswers = 0;
    
    // ID da última pergunta feita
    private String lastQuestionId = "";
    
    // Histórico de todas as perguntas já feitas (formato: "id1;id2;id3;")
    // Usado para evitar repetir combinações de filmes
    private String previousQuestions = "";
    
    // Status do jogo: true = em andamento, false = encerrado
    private boolean isValidGame = true;

    /**
     * Construtor para criar um novo jogo.
     * 
     * @param userId ID do usuário que está iniciando o jogo
     */
    public Game(Long userId) {
        this.userId = userId;
    }

    /**
     * Define a última questão e adiciona ao histórico.
     * 
     * Este método:
     * 1. Adiciona o ID da questão ao histórico (previousQuestions)
     * 2. Atualiza a última questão (lastQuestionId)
     * 
     * Formato do histórico: "id1;id2;id3;"
     * 
     * @param lastQuestion ID da questão a ser adicionada
     */
    public void setLastQuestion(String lastQuestion) {
        if (lastQuestion != null && !lastQuestion.isEmpty()) {
            this.previousQuestions += lastQuestion + ";";
            this.lastQuestionId = lastQuestion;
        }
    }

    /**
     * Retorna a lista de IDs das questões anteriores.
     * 
     * Este método é necessário para evitar repetir combinações de filmes.
     * 
     * Funcionamento:
     * 1. Pega a string "id1;id2;id3;"
     * 2. Divide pelo caractere ";"
     * 3. Remove strings vazias
     * 4. Retorna uma lista: ["id1", "id2", "id3"]
     * 
     * @return Lista de IDs das questões já respondidas, ou lista vazia se nenhuma
     */
    public List<String> getPreviousQuestions() {
        if (previousQuestions == null || previousQuestions.isEmpty()) {
            return Collections.emptyList();
        }
        // Remove strings vazias que podem aparecer após split de ";"
        return Arrays.stream(previousQuestions.split(";"))
                .filter(s -> !s.isEmpty())
                .toList();
    }

    /**
     * Verifica se o jogo ainda está válido (em andamento).
     * 
     * @return true se o jogo está ativo, false se foi encerrado
     */
    public boolean isValidGame() {
        return isValidGame;
    }

    /**
     * Define o status de validade do jogo.
     * 
     * @param validGame true para manter ativo, false para encerrar
     */
    public void setValidGame(boolean validGame) {
        isValidGame = validGame;
    }
}
