package br.com.nayara;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

// Classe que ensina o Spring a criar objetos que não são nossos.
// O ChromeDriver vem do Selenium, então não dá para colocar @Component nele.
@Configuration
public class NavegadorConfig {

    // O objeto devolvido por este método vira um "bean": um objeto cuidado pelo Spring.
    // destroyMethod = "quit" fecha o navegador quando o programa termina.
    // É o que antes fazíamos no bloco finally.
    @Bean(destroyMethod = "quit")
    public WebDriver navegador() {
        return new ChromeDriver();
    }
}