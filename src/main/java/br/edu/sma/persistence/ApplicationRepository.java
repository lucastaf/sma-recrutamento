package br.edu.sma.persistence;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.stereotype.Repository;

import br.edu.sma.domain.ApplicationStatus;
import br.edu.sma.domain.JobApplication;

@Repository
public class ApplicationRepository {
    private final JdbcClient jdbc;

    public ApplicationRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    public long insert(long vacancyId, String arquivoNome, String arquivoArmazenado, String texto, Instant agora) {
        var keys = new GeneratedKeyHolder();
        jdbc.sql("""
                INSERT INTO application (vacancy_id, arquivo_nome, arquivo_armazenado, texto_curriculo,
                                         status, atualizado_em, criado_em)
                VALUES (?, ?, ?, ?, ?, ?, ?)""")
            .params(vacancyId, arquivoNome, arquivoArmazenado, texto, ApplicationStatus.RECEBIDO.name(),
                Times.write(agora), Times.write(agora))
            .update(keys);
        return keys.getKey().longValue();
    }

    public Optional<JobApplication> findById(long id) {
        return jdbc.sql("SELECT * FROM application WHERE id = ?").param(id).query(ApplicationRepository::map).optional();
    }

    public List<JobApplication> findAll(Long vacancyId) {
        if (vacancyId == null) {
            return jdbc.sql("SELECT * FROM application ORDER BY id DESC").query(ApplicationRepository::map).list();
        }
        return jdbc.sql("SELECT * FROM application WHERE vacancy_id = ? ORDER BY id DESC")
            .param(vacancyId).query(ApplicationRepository::map).list();
    }

    public List<JobApplication> findByStatus(Collection<ApplicationStatus> statuses) {
        List<String> names = statuses.stream().map(Enum::name).toList();
        return jdbc.sql("SELECT * FROM application WHERE status IN (:statuses) ORDER BY id")
            .param("statuses", names).query(ApplicationRepository::map).list();
    }

    /** Atualiza o status só se ele ainda for o esperado (controle otimista). Retorna linhas afetadas. */
    public int updateStatus(long id, ApplicationStatus from, ApplicationStatus to, Instant agora) {
        return jdbc.sql("UPDATE application SET status = ?, atualizado_em = ? WHERE id = ? AND status = ?")
            .params(to.name(), Times.write(agora), id, from.name())
            .update();
    }

    public void updateContactData(long id, String nome, String email, String telefone, Instant agora) {
        jdbc.sql("""
                UPDATE application
                   SET nome = COALESCE(?, nome), email = COALESCE(?, email), telefone = COALESCE(?, telefone),
                       atualizado_em = ?
                 WHERE id = ?""")
            .params(nome, email, telefone, Times.write(agora), id)
            .update();
    }

    private static JobApplication map(ResultSet rs, int row) throws SQLException {
        return new JobApplication(
            rs.getLong("id"),
            rs.getLong("vacancy_id"),
            rs.getString("arquivo_nome"),
            rs.getString("arquivo_armazenado"),
            rs.getString("texto_curriculo"),
            rs.getString("nome"),
            rs.getString("email"),
            rs.getString("telefone"),
            ApplicationStatus.valueOf(rs.getString("status")),
            Times.read(rs.getString("atualizado_em")),
            Times.read(rs.getString("criado_em")));
    }
}
