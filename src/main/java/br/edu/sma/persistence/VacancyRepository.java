package br.edu.sma.persistence;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Instant;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.stereotype.Repository;

import br.edu.sma.domain.Vacancy;

@Repository
public class VacancyRepository {
    private final JdbcClient jdbc;

    public VacancyRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    public Vacancy insert(String titulo, String descricao, List<String> requisitos, Instant agora) {
        var keys = new GeneratedKeyHolder();
        jdbc.sql("INSERT INTO vacancy (titulo, descricao, requisitos, criado_em) VALUES (?, ?, ?, ?)")
            .params(titulo, descricao, String.join("\n", requisitos), Times.write(agora))
            .update(keys);
        return new Vacancy(keys.getKey().longValue(), titulo, descricao, requisitos, agora);
    }

    public List<Vacancy> findAll() {
        return jdbc.sql("SELECT * FROM vacancy ORDER BY id DESC").query(VacancyRepository::map).list();
    }

    public Optional<Vacancy> findById(long id) {
        return jdbc.sql("SELECT * FROM vacancy WHERE id = ?").param(id).query(VacancyRepository::map).optional();
    }

    private static Vacancy map(ResultSet rs, int row) throws SQLException {
        List<String> requisitos = Arrays.stream(rs.getString("requisitos").split("\\R"))
            .map(String::trim)
            .filter(s -> !s.isEmpty())
            .toList();
        return new Vacancy(rs.getLong("id"), rs.getString("titulo"), rs.getString("descricao"), requisitos,
            Times.read(rs.getString("criado_em")));
    }
}
