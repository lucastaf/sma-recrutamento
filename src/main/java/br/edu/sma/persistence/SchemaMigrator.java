package br.edu.sma.persistence;

import java.io.IOException;
import java.nio.file.Files;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Arrays;
import java.util.Comparator;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.sql.DataSource;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.jdbc.datasource.init.ScriptUtils;
import org.springframework.stereotype.Component;

import br.edu.sma.config.SmaProperties;
import jakarta.annotation.PostConstruct;

/**
 * Migração simples de schema: aplica os scripts db/V{n}__*.sql com versão maior que
 * PRAGMA user_version e atualiza essa versão. Roda antes do JADE subir.
 */
@Component
public class SchemaMigrator {
    private static final Logger log = LoggerFactory.getLogger(SchemaMigrator.class);
    private static final Pattern VERSION = Pattern.compile("V(\\d+)__.*\\.sql");

    private final DataSource dataSource;
    private final SmaProperties properties;

    public SchemaMigrator(DataSource dataSource, SmaProperties properties) {
        this.dataSource = dataSource;
        this.properties = properties;
    }

    @PostConstruct
    public void migrate() throws IOException, SQLException {
        Files.createDirectories(properties.dataPath());
        Files.createDirectories(properties.uploadsPath());

        Resource[] scripts = new PathMatchingResourcePatternResolver().getResources("classpath:db/V*__*.sql");
        Arrays.sort(scripts, Comparator.comparingInt(SchemaMigrator::version));

        try (Connection connection = dataSource.getConnection()) {
            int current = currentVersion(connection);
            for (Resource script : scripts) {
                int version = version(script);
                if (version <= current) {
                    continue;
                }
                boolean autoCommit = connection.getAutoCommit();
                connection.setAutoCommit(false);
                try {
                    ScriptUtils.executeSqlScript(connection, script);
                    try (Statement st = connection.createStatement()) {
                        st.execute("PRAGMA user_version = " + version);
                    }
                    connection.commit();
                    log.info("Schema migrado para a versão {} ({})", version, script.getFilename());
                } catch (RuntimeException | SQLException e) {
                    connection.rollback();
                    throw e;
                } finally {
                    connection.setAutoCommit(autoCommit);
                }
            }
        }
    }

    private static int currentVersion(Connection connection) throws SQLException {
        try (Statement st = connection.createStatement(); ResultSet rs = st.executeQuery("PRAGMA user_version")) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    private static int version(Resource resource) {
        Matcher m = VERSION.matcher(resource.getFilename() == null ? "" : resource.getFilename());
        if (!m.matches()) {
            throw new IllegalStateException("Nome de migração inválido: " + resource.getFilename());
        }
        return Integer.parseInt(m.group(1));
    }
}
