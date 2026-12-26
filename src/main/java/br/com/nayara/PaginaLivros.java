package br.com.nayara;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.springframework.stereotype.Component;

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

    private final WebDriver driver;

    public PaginaLivros(WebDriver driver) {
        this.driver = driver;
    }

    public void abrir(String url) {
        driver.get(url);
        driver.manage().window().maximize();
    }

    public List<Livro> lerLivros() {
        return driver.findElements(CARTAO).stream()
                .map(this::lerLivro)
                .toList();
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

        botoes.getFirst().click();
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
    private BigDecimal converterPreco(String texto) {
        return new BigDecimal(texto.replaceAll("[^0-9.]", ""));
    }

    // "star-rating Three" -> 3
    private int converterNota(String classes) {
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
}

