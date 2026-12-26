package br.com.nayara;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

// CommandLineRunner: o Spring chama o método run() assim que termina de iniciar.
// É aqui que fica o passo a passo do robô.
@Component
public class RoboLivros implements CommandLineRunner {

    private final PaginaLivros pagina;
    private final ExportadorCsv exportador;
    private final String url;
    private final Path arquivo;

    // O Spring entrega as duas classes prontas.
    // @Value busca o valor no application.properties.
    public RoboLivros(PaginaLivros pagina,
                      ExportadorCsv exportador,
                      @Value("${robo.url}") String url,
                      @Value("${robo.arquivo}") String arquivo) {
        this.pagina = pagina;
        this.exportador = exportador;
        this.url = url;
        this.arquivo = Path.of(arquivo);
    }

    @Override
    public void run(String... args) throws Exception {
        pagina.abrir(url);

        // Junta os livros de todas as páginas.
        List<Livro> livros = new ArrayList<>();
        int numeroPagina = 1;

        // Primeiro lê a página, depois pergunta se existe outra.
        // Por isso do-while: a primeira página é sempre lida.
        do {
            List<Livro> livrosDaPagina = pagina.lerLivros();
            livros.addAll(livrosDaPagina);
            System.out.println("Página " + numeroPagina + ": " + livrosDaPagina.size() + " livros");
            numeroPagina++;
        } while (pagina.irParaProxima());

        exportador.exportar(livros, arquivo);
        System.out.println(livros.size() + " livros salvos em " + arquivo.toAbsolutePath());
    }
}