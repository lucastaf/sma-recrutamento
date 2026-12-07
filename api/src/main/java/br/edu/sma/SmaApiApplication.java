package br.edu.sma;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class SmaApiApplication {
    public static void main(String[] args) {
        SpringApplication.run(SmaApiApplication.class, args);
    }
}
