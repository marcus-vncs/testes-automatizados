package tutorial;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.*;

/**
 * 📚 TUTORIAL: Introdução a Mocks com Mockito
 *
 * ═══════════════════════════════════════════════════════════════════════════
 *
 * O QUE SÃO MOCKS?
 *
 * Mocks são "objetos falsos" (dubles) que simulam o comportamento de objetos reais.
 * São usados para isolar a unidade que você está testando.
 *
 * ═══════════════════════════════════════════════════════════════════════════
 *
 * POR QUE USAR MOCKS?
 *
 * 1. Verificacoes
 * - Verica se um metodo foi chamado
 * - Valida parametros passados
 *
 * 2. Controle de dependencias
 * - Podemos realizar testes mesmo sem ter todas as dependencias prontas
 * - Definimos exatamente o que queremos de retorno nos mocks
 *
 * 3. Isolar Dependencias
 * - Conseguimos focar o teste apenas nas classes ou metodos que queremos testar
 *
 * 4. Velocidade
 * - Testes focados em pontos especificos tendem a ser mais rapidos
 *
 * Imagine que você está testando um carro:
 *
 * ❌ SEM MOCK:
 * - Precisa de estrada real
 * - Precisa de gasolina real
 * - Precisa dirigir de verdade
 * - Lento, caro, perigoso
 *
 * ✅ COM MOCK:
 * - Simulador de direção
 * - Controla velocidade, terreno, clima
 * - Rápido, seguro, controlado
 *
 *
 * CONCEITOS PRINCIPAIS:
 *
 * 1. @Mock - Cria um objeto falso (Se for um bean - @MockBean)
 * 2. given().willReturn() - Define o que o mock retorna
 * 3. verify() - Verifica se um método foi chamado
 **/

// @InjectMocks

@ExtendWith(MockitoExtension.class)
public class BasicoMocks {

    @Mock
    private List<String> mockList;

    @Test
    void mockSemConfig() {
        // When - Chama métodos no mock sem configurar nada
        int size = mockList.size(); // int
        String firstElement = mockList.get(0); // String - Object
        boolean isEmpty = mockList.isEmpty(); // boolean

        System.out.println(size); // 0
        System.out.println(firstElement); // null
        System.out.println(isEmpty); // false
    }


    @Test
    void mockComConfig() {
        // Given
        given(mockList.size()).willReturn(3);
        given(mockList.get(0)).willReturn("Ana");
        given(mockList.isEmpty()).willReturn(false);

        // When - Chama métodos no mock sem configurar nada
        int size = mockList.size(); // int
        String firstElement = mockList.get(0); // String - Object
        boolean isEmpty = mockList.isEmpty(); // boolean

        System.out.println(size); // 0
        System.out.println(firstElement); // null
        System.out.println(isEmpty); // false
    }

    @Test
    void mockComVerify() {
        System.out.println("╔═══════════════════════════════════════════════════════════════╗");
        System.out.println("║ TESTE 3: Verificando Chamadas de Métodos                     ║");
        System.out.println("╚═══════════════════════════════════════════════════════════════╝\n");

        mockList.add("Java");
        mockList.add("Python");
        mockList.get(0);
        mockList.size();

        verify(mockList, times(2)).add(anyString());
        verify(mockList, times(1)).get(0);
        verify(mockList).size();
        verify(mockList, times(0)).clear();
        verify(mockList, never()).clear();
    }

    @Test
    void mockComVerify2() {

        mockList.add("Java");

        verify(mockList, times(1)).add("");
    }

    /**
     * Argument Matchers permitem configurar mocks para "qualquer" valor.
     *
     * Útil quando você não quer especificar o valor exato.
     *
     * Matchers comuns:
     * - any()        ← Qualquer objeto
     * - anyString()  ← Qualquer String
     * - anyInt()     ← Qualquer int
     * - anyList()    ← Qualquer List
     * - eq(valor)    ← Valor específico
     */

}
