package br.com.nayara;

import java.math.BigDecimal;

public record Livro(String titulo, BigDecimal preco, int nota, boolean disponivel) {

}
