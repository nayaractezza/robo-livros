package br.com.nayara;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PaginaLivrosTest {

    @Test
    void deveRemoverSimboloDoPreco() {
        // assertEquals(valor esperado, valor obtido)
        assertEquals(new BigDecimal("37.59"), PaginaLivros.converterPreco("£37.59"));
    }

    // Roda o mesmo teste uma vez para cada linha do CsvSource.
    @ParameterizedTest
    @CsvSource({
            "star-rating One, 1",
            "star-rating Five, 5",
            "star-rating, 0"
    })
    void deveConverterNota(String classes, int notaEsperada) {
        assertEquals(notaEsperada, PaginaLivros.converterNota(classes));
    }
}