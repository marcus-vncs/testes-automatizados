package com.letscode.moveisbattle.validator;

import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.function.Predicate;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Validador de formato de email.
 * 
 * Esta classe valida se uma string está no formato de email válido.
 * Usa expressão regular (regex) para fazer a validação.
 * 
 * Implementa Predicate<String> para:
 * - Poder ser usado como função
 * - Integrar com streams e lambdas do Java 8+
 * - Seguir convenções do Java funcional
 * 
 * Formato aceito:
 * - nome@dominio.extensao
 * - Permite letras, números, pontos, underscores, % + e -
 * - Domínio deve ter pelo menos 2 caracteres na extensão
 * 
 * Exemplos válidos:
 * - usuario@email.com
 * - nome.sobrenome@empresa.com.br
 * - usuario123@dominio.co
 * 
 * Exemplos inválidos:
 * - usuario@email (sem extensão)
 * - @email.com (sem nome)
 * - usuario@.com (sem domínio)
 */
@Service  // Indica que esta classe é um serviço gerenciado pelo Spring
@AllArgsConstructor  // Lombok cria um construtor com todos os campos
public class EmailValidator implements Predicate<String> {

    /**
     * Expressão regular para validar formato de email.
     * 
     * Estrutura da regex:
     * - ^[A-Z0-9._%+-]+ : início, aceita letras, números e alguns símbolos
     * - @ : arroba obrigatório
     * - [A-Z0-9.-]+ : domínio
     * - \\. : ponto literal
     * - [A-Z]{2,6}$ : extensão de 2 a 6 caracteres
     * 
     * CASE_INSENSITIVE: aceita maiúsculas e minúsculas
     */
    public static final Pattern VALID_EMAIL_ADDRESS_REGEX =
            Pattern.compile("^[A-Z0-9._%+-]+@[A-Z0-9.-]+\\.[A-Z]{2,6}$", Pattern.CASE_INSENSITIVE);

    /**
     * Valida se uma string é um email válido.
     * 
     * Método da interface Predicate<String>.
     * Pode ser usado como: emailValidator.test("usuario@email.com")
     * 
     * @param email string a ser validada
     * @return true se o email for válido, false caso contrário
     */
    @Override
    public boolean test(String email) {
        Matcher matcher = VALID_EMAIL_ADDRESS_REGEX.matcher(email);
        return matcher.find();
    }
}
