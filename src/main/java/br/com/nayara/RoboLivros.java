package br.com.nayara;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

// CommandLineRunner: o Spring chama o método run() assim que termina de iniciar.
// É aqui que fica o passo a passo do robô.
@Component
public class RoboLivros implements CommandLineRunner {
    private static final Logger log = LoggerFactory.getLogger(RoboLivros.class);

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
        // As chaves {} são preenchidas, em ordem, pelos valores seguintes.
        log.info("Iniciando coleta em {}", url);
        pagina.abrir(url);

        // Junta os livros de todas as páginas.
        List<Livro> livros = new ArrayList<>();
        int numeroPagina = 1;

        // do-while: a primeira página é sempre lida.
        do {
            List<Livro> livrosDaPagina = pagina.lerLivros();
            livros.addAll(livrosDaPagina);
            log.info("Página {}: {} livros", numeroPagina, livrosDaPagina.size());
            numeroPagina++;
        } while (pagina.irParaProxima());

        // Terminar sem dados não é sucesso. Melhor falhar do que gerar planilha vazia.
        if (livros.isEmpty()) {
            throw new IllegalStateException("Nenhum livro coletado. O site pode ter mudado.");
        }

        exportador.exportar(livros, arquivo);
        log.info("{} livros salvos em {}", livros.size(), arquivo.toAbsolutePath());
    }
}