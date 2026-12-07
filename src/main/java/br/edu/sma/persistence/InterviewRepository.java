package br.edu.sma.persistence;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.stereotype.Repository;

import br.edu.sma.domain.Interview;
import br.edu.sma.domain.InterviewStatus;
import br.edu.sma.domain.TimeSlot;

@Repository
public class InterviewRepository {
    private final JdbcClient jdbc;

    public InterviewRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    public long insert(long applicationId, Long proposalSlotId, TimeSlot slot, Instant agora) {
        var keys = new GeneratedKeyHolder();
        jdbc.sql("""
                INSERT INTO interview (application_id, proposal_slot_id, entrevistador_id, inicio, fim, status, criado_em)
                VALUES (?, ?, ?, ?, ?, ?, ?)""")
            .params(applicationId, proposalSlotId, slot.entrevistadorId(), Times.write(slot.inicio()),
                Times.write(slot.fim()), InterviewStatus.CONFIRMADA.name(), Times.write(agora))
            .update(keys);
        return keys.getKey().longValue();
    }

    public Optional<Interview> findById(long id) {
        return jdbc.sql("SELECT * FROM interview WHERE id = ?").param(id).query(InterviewRepository::map).optional();
    }

    public List<Interview> findAll() {
        return jdbc.sql("SELECT * FROM interview ORDER BY inicio").query(InterviewRepository::map).list();
    }

    public List<TimeSlot> findConfirmedSlots() {
        return jdbc.sql("SELECT * FROM interview WHERE status = 'CONFIRMADA'")
            .query(InterviewRepository::map).list().stream()
            .map(Interview::toTimeSlot)
            .toList();
    }

    public List<Interview> findDueReminders(Instant from, Instant to) {
        return jdbc.sql("""
                SELECT * FROM interview
                 WHERE status = 'CONFIRMADA' AND lembrete_enviado = 0 AND inicio > ? AND inicio <= ?""")
            .params(Times.write(from), Times.write(to))
            .query(InterviewRepository::map).list();
    }

    /** Marca o lembrete como enviado. Retorna 0 se outro processo já tinha marcado. */
    public int markReminderSent(long id) {
        return jdbc.sql("UPDATE interview SET lembrete_enviado = 1 WHERE id = ? AND lembrete_enviado = 0")
            .param(id).update();
    }

    public int updateStatus(long id, InterviewStatus from, InterviewStatus to) {
        return jdbc.sql("UPDATE interview SET status = ? WHERE id = ? AND status = ?")
            .params(to.name(), id, from.name()).update();
    }

    private static Interview map(ResultSet rs, int row) throws SQLException {
        long slot = rs.getLong("proposal_slot_id");
        Long proposalSlotId = rs.wasNull() ? null : slot;
        return new Interview(
            rs.getLong("id"),
            rs.getLong("application_id"),
            proposalSlotId,
            rs.getString("entrevistador_id"),
            Times.read(rs.getString("inicio")),
            Times.read(rs.getString("fim")),
            InterviewStatus.valueOf(rs.getString("status")),
            rs.getInt("lembrete_enviado") == 1,
            Times.read(rs.getString("criado_em")));
    }
}
