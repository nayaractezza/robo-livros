package br.com.nayara;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

// Marca o ponto de partida do Spring Boot. Ao iniciar, ele procura neste pacote
// (br.com.nayara) as classes anotadas e cria os objetos delas.
@SpringBootApplication
public class Main {

    static void main(String[] args) {
        // Liga o Spring. A partir daqui, é ele quem cria e conecta os objetos.
        SpringApplication.run(Main.class, args);
    }
}