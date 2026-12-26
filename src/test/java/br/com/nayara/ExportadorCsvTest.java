package br.com.nayara;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ExportadorCsvTest {

    // O JUnit cria uma pasta temporária e apaga no final.
    @TempDir
    Path pasta;

    @Test
    void deveProtegerTituloComPontoEVirgulaEAspas() throws Exception {
        // Preparar
        Path arquivo = pasta.resolve("teste.csv");
        Livro livro = new Livro("Duna; \"Edição\"", new BigDecimal("54.86"), 5, true);

        // Executar
        new ExportadorCsv().exportar(List.of(livro), arquivo);

        // Conferir: cabeçalho + 1 livro
        List<String> linhas = Files.readAllLines(arquivo);
        assertEquals(2, linhas.size());
        assertEquals("\"Duna; \"\"Edição\"\"\";54,86;5;Sim", linhas.get(1));
    }
}