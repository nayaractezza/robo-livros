package br.com.nayara;

import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

// Funciona como o @Component. O nome só deixa claro que aqui há uma regra do sistema.
@Service
public class ExportadorCsv {

    // Marca invisível no início do arquivo, para o Excel mostrar os acentos corretamente.
    private static final String BOM = "\uFEFF";

    public void exportar(List<Livro> livros, Path arquivo) throws IOException {
        StringBuilder csv = new StringBuilder(BOM);
        csv.append("Título;Preço;Nota;Disponível\n");

        for (Livro livro : livros) {
            csv.append(entreAspas(livro.titulo())).append(';')
                    .append(livro.preco().toString().replace('.', ',')).append(';')
                    .append(livro.nota()).append(';')
                    .append(livro.disponivel() ? "Sim" : "Não").append('\n');
        }

        Files.writeString(arquivo, csv);
    }

    // As aspas evitam que um ; dentro do título quebre a coluna.
    // Se o título já tiver aspas, elas são duplicadas, como manda o formato CSV.
    private String entreAspas(String texto) {
        return '"' + texto.replace("\"", "\"\"") + '"';
    }
}