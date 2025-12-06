package com.letscode.moveisbattle.service.impl;

import com.letscode.moveisbattle.model.ConfirmationToken;
import com.letscode.moveisbattle.repository.ConfirmationTokenRepository;
import com.letscode.moveisbattle.service.ConfirmationTokenService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Optional;

/**
 * Implementação do serviço de tokens de confirmação.
 * 
 * Esta classe implementa a lógica de negócio para gerenciar tokens de confirmação de email.
 * Age como intermediária entre o controller e o repository.
 * 
 * Responsabilidades:
 * - Salvar novos tokens
 * - Buscar tokens existentes
 * - Marcar tokens como confirmados
 * 
 * Observação: Esta implementação é simples porque apenas delega para o repository.
 * Em casos mais complexos, aqui seria o lugar para adicionar validações e lógica de negócio.
 */
@Service  // Indica que esta classe é um serviço gerenciado pelo Spring
@AllArgsConstructor  // Lombok cria um construtor com todos os campos
public class ConfirmationTokenServiceImpl implements ConfirmationTokenService {

    // Repositório para acessar tokens no banco de dados
    private final ConfirmationTokenRepository confirmationTokenRepository;

    /**
     * Salva um token de confirmação no banco de dados.
     * 
     * Simplesmente delega a operação para o repository.
     * 
     * @param confirmationToken token a ser salvo
     */
    @Override
    public void saveConfirmationToken(ConfirmationToken confirmationToken) {
        confirmationTokenRepository.save(confirmationToken);
    }

    /**
     * Busca um token específico no banco de dados.
     * 
     * @param token string do token a buscar
     * @return Optional com o token encontrado, ou vazio se não existir
     */
    @Override
    public Optional<ConfirmationToken> getToken(String token) {
        return confirmationTokenRepository.findByToken(token);
    }

    /**
     * Marca um token como confirmado, registrando o momento atual.
     * 
     * Usa LocalDateTime.now() para registrar o momento exato da confirmação.
     * 
     * @param token string do token a confirmar
     * @return número de registros atualizados
     */
    @Override
    public int setConfirmedAt(String token) {
        return confirmationTokenRepository.updateConfirmedAt(
                token, LocalDateTime.now());
    }
}
