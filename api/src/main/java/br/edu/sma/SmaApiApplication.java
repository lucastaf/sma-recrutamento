package br.edu.sma;

import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;

@SpringBootApplication
public class SmaApiApplication {
    public static void main(String[] args) {
        // headless(false) só importa com JADE_GUI=true (RMA, DF, Sniffer); sem display o JADE ignora a GUI.
        new SpringApplicationBuilder(SmaApiApplication.class).headless(false).run(args);
    }
}
