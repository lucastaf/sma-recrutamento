package br.edu.sma.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;
import java.util.List;

/** Configuração própria da aplicação, lida do prefixo {@code sma} (ver application.yml e .env.example). */
@ConfigurationProperties(prefix = "sma")
public record SmaProperties(Cors cors, Jade jade, Minio minio, Llm llm, Mail mail) {

    public record Cors(List<String> allowedOrigins) {}

    public record Jade(boolean enabled, int port) {}

    public record Minio(String endpoint, String accessKey, String secretKey, String bucket) {}

    public record Llm(String apiKey, String model, Duration timeout) {
        public boolean configured() {
            return apiKey != null && !apiKey.isBlank();
        }
    }

    public record Mail(String from) {}
}
