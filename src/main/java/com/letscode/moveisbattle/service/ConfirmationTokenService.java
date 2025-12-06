package com.letscode.moveisbattle.service;

import com.letscode.moveisbattle.model.ConfirmationToken;

import java.util.Optional;

/**
 * Interface de serviço para gerenciar tokens de confirmação de email.
 * 
 * Responsabilidades:
 * - Salvar novos tokens no banco
 * - Buscar tokens existentes
 * - Marcar tokens como confirmados
 * 
 * Este serviço é usado durante o processo de registro e confirmação de novos usuários.
 */
public interface ConfirmationTokenService {

    /**
     * Salva um token de confirmação no banco de dados.
     * 
     * Chamado quando um novo usuário se registra.
     * 
     * @param confirmationToken token a ser salvo
     */
    void saveConfirmationToken(ConfirmationToken confirmationToken);

    /**
     * Busca um token específico no banco de dados.
     * 
     * Usado quando o usuário clica no link de confirmação.
     * 
     * @param token string do token a buscar
     * @return Optional com o token encontrado, ou vazio se não existir
     */
    Optional<ConfirmationToken> getToken(String token);

    /**
     * Marca um token como confirmado, registrando a data/hora.
     * 
     * Chamado quando o usuário confirma seu email com sucesso.
     * 
     * @param token string do token a confirmar
     * @return número de registros atualizados
     */
    int setConfirmedAt(String token);
}
