package br.edu.sma.config;

import java.nio.file.Path;
import java.time.ZoneId;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

/** Configuração do SMA (application.yml, prefixo "sma"; sobrescrevível por variáveis SMA_*). */
@ConfigurationProperties("sma")
public record SmaProperties(
    @DefaultValue("data") String dataDir,
    @DefaultValue("http://localhost:7070") String baseUrl,
    @DefaultValue("America/Sao_Paulo") String timezone,
    @DefaultValue("claude") String analyzer,
    @DefaultValue Email email,
    @DefaultValue("48") int proposalTtlHours,
    @DefaultValue Jade jade
) {
    public record Email(@DefaultValue("smtp") String sender, @DefaultValue("rh@empresa.local") String from) {
    }

    public record Jade(@DefaultValue("true") boolean enabled, @DefaultValue("true") boolean gui) {
    }

    public ZoneId zoneId() {
        return ZoneId.of(timezone);
    }

    public Path dataPath() {
        return Path.of(dataDir);
    }

    public Path uploadsPath() {
        return dataPath().resolve("uploads");
    }
}
