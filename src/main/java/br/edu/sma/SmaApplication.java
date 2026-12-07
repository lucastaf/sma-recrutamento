package br.edu.sma;

import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

/**
 * Ponto de entrada. O Spring Boot sobe a API REST, serve o frontend React e
 * hospeda o container JADE (ver {@link br.edu.sma.jade.JadePlatform}).
 */
@SpringBootApplication
@ConfigurationPropertiesScan
public class SmaApplication {

    public static void main(String[] args) {
        new SpringApplicationBuilder(SmaApplication.class)
            // O Spring liga o modo headless por padrão; a GUI do JADE (RMA, Sniffer, DF) precisa dele desligado.
            .headless(false)
            .run(args);
    }
}
