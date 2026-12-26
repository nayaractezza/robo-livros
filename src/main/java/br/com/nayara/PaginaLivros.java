package br.com.nayara;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.springframework.stereotype.Component;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.util.Optional;

import java.time.Duration;
import java.util.ArrayList;

import java.math.BigDecimal;
import java.util.List;

@Component
public class PaginaLivros {
    private static final By CARTAO = By.cssSelector("article.product_pod");
    private static final By TITULO = By.cssSelector("h3 a");
    private static final By PRECO = By.cssSelector("p.price_color");
    private static final By NOTA = By.cssSelector("p.star-rating");
    private static final By ESTOQUE = By.cssSelector("p.availability");
    // Botão "next". Ele não existe na última página.
    private static final By PROXIMA = By.cssSelector("li.next a");
    // Quantas vezes tentar ler cada livro antes de desistir.
    private static final int MAX_TENTATIVAS = 3;

    // Logger: escreve mensagens com data, hora e nível (INFO, WARN, ERROR).
    private static final Logger log = LoggerFactory.getLogger(PaginaLivros.class);

    private final WebDriver driver;
    private final WebDriverWait espera;

    public PaginaLivros(WebDriver driver) {
        this.driver = driver;
        // Tempo máximo de espera. Se passar disso, lança TimeoutException.
        this.espera = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    public void abrir(String url) {
        driver.get(url);
        driver.manage().window().maximize();
    }


    // Optional: uma "caixa" que pode ter um livro ou estar vazia.
    // Evita devolver null e obriga quem chama a tratar os dois casos.
    private Optional<Livro> lerComTentativas(WebElement cartao) {
        for (int tentativa = 1; tentativa <= MAX_TENTATIVAS; tentativa++) {
            try {
                // Deu certo: o return já sai do método, sem novas tentativas.
                return Optional.of(lerLivro(cartao));
            } catch (RuntimeException erro) {
                log.warn("Tentativa {} de {} falhou: {}",
                        tentativa, MAX_TENTATIVAS, erro.getClass().getSimpleName());
                pausar();
            }
        }

        // Só chega aqui quando todas as tentativas se esgotaram.
        log.error("Livro não coletado: {}", descobrirTitulo(cartao));
        return Optional.empty();
    }

    // O título também pode falhar, e isso não deve derrubar o robô.
    private String descobrirTitulo(WebElement cartao) {
        try {
            return cartao.findElement(TITULO).getDomAttribute("title");
        } catch (RuntimeException erro) {
            return "título não identificado";
        }
    }

    // Espera meio segundo, para dar tempo de o problema passar.
    private void pausar() {
        try {
            Thread.sleep(500);
        } catch (InterruptedException erro) {
            // Avisa ao Java que alguém pediu para parar.
            Thread.currentThread().interrupt();
        }
    }

    public List<Livro> lerLivros() {
        // Só continua quando existir pelo menos um livro na página.
        espera.until(ExpectedConditions.presenceOfElementLocated(CARTAO));

        List<Livro> livros = new ArrayList<>();
        for (WebElement cartao : driver.findElements(CARTAO)) {
            // Só adiciona se a leitura deu certo em alguma tentativa.
            lerComTentativas(cartao).ifPresent(livros::add);
        }
        return livros;
    }

    // Vai para a próxima página.
    // Devolve true se conseguiu e false se já estava na última.
    public boolean irParaProxima() {
        // findElements (plural) devolve uma lista vazia quando não acha nada.
        // findElement (singular) lançaria um erro.
        List<WebElement> botoes = driver.findElements(PROXIMA);

        if (botoes.isEmpty()) {
            return false;
        }

        // Guarda um livro da página atual antes de clicar.
        WebElement cartaoAntigo = driver.findElement(CARTAO);
        botoes.getFirst().click();

        // Espera esse livro sumir: é a prova de que a página trocou.
        // Sem isso, o robô poderia ler a mesma página duas vezes.
        espera.until(ExpectedConditions.stalenessOf(cartaoAntigo));
        return true;
    }

    private Livro lerLivro(WebElement cartao) {
        String titulo = cartao.findElement(TITULO).getDomAttribute("title");

        BigDecimal preco = converterPreco(cartao.findElement(PRECO).getText());
        int nota = converterNota(cartao.findElement(NOTA).getDomAttribute("class"));
        boolean disponivel = cartao.findElement(ESTOQUE).getText().contains("In stock");

        return new Livro(titulo, preco, nota, disponivel);
    }

    // "£37.59" -> 37.59
//    private BigDecimal converterPreco(String texto) {
    static BigDecimal converterPreco(String texto) {
        return new BigDecimal(texto.replaceAll("[^0-9.]", ""));
    }

    // "star-rating Three" -> 3
//    private int converterNota(String classes) {
    static int converterNota(String classes) {
        String nota = classes.replace("star-rating", "").trim();
        return switch (nota) {
            case "One" -> 1;
            case "Two" -> 2;
            case "Three" -> 3;
            case "Four" -> 4;
            case "Five" -> 5;
            default -> 0;
        };
    }

    // Conta os cartões que aparecem na página, sem ler os dados deles.
    public int contarLivros() {
        return driver.findElements(CARTAO).size();
    }

}

