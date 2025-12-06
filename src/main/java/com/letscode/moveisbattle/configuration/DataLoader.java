package com.letscode.moveisbattle.configuration;

import com.letscode.moveisbattle.model.AppUser;
import com.letscode.moveisbattle.model.Movie;
import com.letscode.moveisbattle.model.UserStatus;
import com.letscode.moveisbattle.model.enums.UserRole;
import com.letscode.moveisbattle.repository.MovieRepository;
import com.letscode.moveisbattle.repository.UserRepository;
import com.letscode.moveisbattle.repository.UserStatusRepository;
import lombok.AllArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.util.Arrays;

/**
 * Carregador de dados iniciais da aplicação.
 * 
 * Esta classe é executada automaticamente quando a aplicação inicia, e serve para
 * popular o banco de dados com informações iniciais:
 * - Lista de filmes/séries para o jogo
 * - Usuários de teste (Ana e Pedro) já cadastrados e prontos para usar
 */
@Component  // Indica que esta classe é um componente gerenciado pelo Spring
@Profile("!test")  // Não executa quando estamos rodando testes automatizados
@AllArgsConstructor  // Lombok cria um construtor com todos os campos
public class DataLoader implements CommandLineRunner {

    // Repositórios para salvar os dados no banco
    private final MovieRepository movieRepository;
    private final UserRepository userRepository;
    private final UserStatusRepository userStatusRepository;

    /**
     * Método que é executado automaticamente na inicialização da aplicação.
     * Carrega filmes e usuários de teste no banco de dados.
     */
    @Override
    public void run(String... args) throws Exception {
        // Cria 10 filmes/séries com suas notas do IMDb
        // Formato: (id, código IMDb, título, nota)
        Movie m1 = new Movie("1", "tt8706598", "The Hitman's Bodyguard: The Hitman vs. The Bodyguard", 6.9);
        Movie m2 = new Movie("2", "tt3450958", "War for the Planet of the Apes", 7.4);
        Movie m3 = new Movie("3", "tt3076658", "Creed", 7.6);
        Movie m4 = new Movie("4", "tt3397884", "Sicario", 7.6);
        Movie m5 = new Movie("5", "tt3460252", "The Hateful Eight", 7.8);
        Movie m6 = new Movie("6", "tt3553976", "Captain Fantastic", 7.9);
        Movie m7 = new Movie("7", "tt2119532", "Hacksaw Ridge", 8.1);
        Movie m8 = new Movie("8", "tt9288030", "Reacher", 8.3);
        Movie m9 = new Movie("9", "tt10986410", "Ted Lasso", 8.8);
        Movie m10 = new Movie("10", "tt11126994", "Arcane", 9.1);

        // Salva todos os filmes no banco de dados de uma vez
        movieRepository.saveAll(Arrays.asList(m1, m2, m3, m4, m5, m6, m7, m8, m9, m10));

        // Cria usuário de teste: Pedro
        // Senha: "pedro" (já criptografada com BCrypt)
        AppUser appUserPedro = new AppUser("Pedro", "Santos", "pedro@mail.com", "pedro", UserRole.USER);
        appUserPedro.setEnabled(true);  // Conta ativada
        appUserPedro.setLocked(false);  // Conta não bloqueada
        appUserPedro.setPassword("$2a$10$1y/e8qyb6R5vpldh.JrItujQG.xheUAHg2vFUtI0sEzCUtI3.qj9O");

        // Cria usuário de teste: Ana
        // Senha: "ana" (já criptografada com BCrypt)
        AppUser appUserAna = new AppUser("Ana", "De Oliveira", "ana@mail.com", "ana", UserRole.USER);
        appUserAna.setEnabled(true);  // Conta ativada
        appUserAna.setLocked(false);  // Conta não bloqueada
        appUserAna.setPassword("$2a$10$wourUIpMjMd0i4g2yswa7OTrGvElA.TEirOj1S3RcwAKRHr8VV6La");

        // Salva os usuários no banco de dados
        AppUser savedAna = userRepository.save(appUserAna);
        AppUser savedPedro = userRepository.save(appUserPedro);

        // Cria o status inicial para cada usuário (pontuação, jogos jogados, etc)
        UserStatus anaStatus = new UserStatus(savedAna.getId());
        UserStatus pedroStatus = new UserStatus(savedPedro.getId());

        // Salva o status dos usuários no banco
        userStatusRepository.saveAll(Arrays.asList(anaStatus, pedroStatus));
    }
}

