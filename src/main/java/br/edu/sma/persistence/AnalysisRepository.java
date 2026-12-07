package br.edu.sma.persistence;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import br.edu.sma.domain.Analysis;
import br.edu.sma.domain.Recommendation;

@Repository
public class AnalysisRepository {
    private final JdbcClient jdbc;

    public AnalysisRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    public void save(Analysis a) {
        jdbc.sql("""
                INSERT OR REPLACE INTO analysis (application_id, nota, recomendacao, resumo, requisitos_atendidos,
                    requisitos_faltantes, pontos_fortes, pontos_atencao, analisador, modelo, criado_em)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)""")
            .params(a.applicationId(), a.nota(), a.recomendacao().name(), a.resumo(),
                Json.write(a.requisitosAtendidos()), Json.write(a.requisitosFaltantes()),
                Json.write(a.pontosFortes()), Json.write(a.pontosAtencao()),
                a.analisador(), a.modelo(), Times.write(a.criadoEm()))
            .update();
    }

    public Optional<Analysis> findByApplicationId(long applicationId) {
        return jdbc.sql("SELECT * FROM analysis WHERE application_id = ?")
            .param(applicationId).query(AnalysisRepository::map).optional();
    }

    public List<Analysis> findAll() {
        return jdbc.sql("SELECT * FROM analysis").query(AnalysisRepository::map).list();
    }

    private static Analysis map(ResultSet rs, int row) throws SQLException {
        return new Analysis(
            rs.getLong("application_id"),
            rs.getInt("nota"),
            Recommendation.valueOf(rs.getString("recomendacao")),
            rs.getString("resumo"),
            Json.readList(rs.getString("requisitos_atendidos")),
            Json.readList(rs.getString("requisitos_faltantes")),
            Json.readList(rs.getString("pontos_fortes")),
            Json.readList(rs.getString("pontos_atencao")),
            rs.getString("analisador"),
            rs.getString("modelo"),
            Times.read(rs.getString("criado_em")));
    }
}
