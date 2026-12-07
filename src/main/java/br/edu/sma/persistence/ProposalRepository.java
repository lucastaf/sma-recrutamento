package br.edu.sma.persistence;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.stereotype.Repository;

import br.edu.sma.domain.Proposal;
import br.edu.sma.domain.ProposalSlot;
import br.edu.sma.domain.ProposalStatus;
import br.edu.sma.domain.TimeSlot;

@Repository
public class ProposalRepository {
    private final JdbcClient jdbc;

    public ProposalRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    public long insert(long applicationId, String tokenHash, Instant expiraEm, Instant agora) {
        var keys = new GeneratedKeyHolder();
        jdbc.sql("INSERT INTO proposal (application_id, token_hash, status, expira_em, criado_em) VALUES (?, ?, ?, ?, ?)")
            .params(applicationId, tokenHash, ProposalStatus.PENDENTE.name(), Times.write(expiraEm), Times.write(agora))
            .update(keys);
        return keys.getKey().longValue();
    }

    public long insertSlot(long proposalId, TimeSlot slot) {
        var keys = new GeneratedKeyHolder();
        jdbc.sql("INSERT INTO proposal_slot (proposal_id, entrevistador_id, inicio, fim) VALUES (?, ?, ?, ?)")
            .params(proposalId, slot.entrevistadorId(), Times.write(slot.inicio()), Times.write(slot.fim()))
            .update(keys);
        return keys.getKey().longValue();
    }

    public Optional<Proposal> findById(long id) {
        return jdbc.sql("SELECT * FROM proposal WHERE id = ?").param(id).query(ProposalRepository::map).optional();
    }

    public Optional<Proposal> findByTokenHash(String tokenHash) {
        return jdbc.sql("SELECT * FROM proposal WHERE token_hash = ?").param(tokenHash)
            .query(ProposalRepository::map).optional();
    }

    public List<Proposal> findAll() {
        return jdbc.sql("SELECT * FROM proposal ORDER BY id DESC").query(ProposalRepository::map).list();
    }

    public List<Long> findIdsByStatus(ProposalStatus status) {
        return jdbc.sql("SELECT id FROM proposal WHERE status = ? ORDER BY id").param(status.name())
            .query(Long.class).list();
    }

    public List<Proposal> findByApplicationAndStatus(long applicationId, ProposalStatus status) {
        return jdbc.sql("SELECT * FROM proposal WHERE application_id = ? AND status = ?")
            .params(applicationId, status.name()).query(ProposalRepository::map).list();
    }

    public Optional<ProposalSlot> findSlot(long slotId) {
        return jdbc.sql("SELECT * FROM proposal_slot WHERE id = ?").param(slotId)
            .query(ProposalRepository::mapSlot).optional();
    }

    public List<ProposalSlot> findSlots(long proposalId) {
        return jdbc.sql("SELECT * FROM proposal_slot WHERE proposal_id = ? ORDER BY inicio")
            .param(proposalId).query(ProposalRepository::mapSlot).list();
    }

    /**
     * Horários reservados: slots de propostas pendentes ainda válidas, mais o horário escolhido
     * de propostas já respondidas que o agente de agendamento ainda não processou.
     */
    public List<TimeSlot> findReservedSlots(Instant agora) {
        return jdbc.sql("""
                SELECT s.* FROM proposal_slot s JOIN proposal p ON p.id = s.proposal_id
                 WHERE (p.status = 'PENDENTE' AND p.expira_em > ? AND s.recusado = 0)
                    OR (p.status = 'RESPONDIDA' AND p.slot_escolhido_id = s.id)""")
            .param(Times.write(agora))
            .query(ProposalRepository::mapSlot).list().stream()
            .map(ProposalSlot::toTimeSlot)
            .toList();
    }

    /** Horários que o candidato já recusou (ou que não puderam ser confirmados). */
    public List<TimeSlot> findRefusedSlots(long applicationId) {
        return jdbc.sql("""
                SELECT s.* FROM proposal_slot s JOIN proposal p ON p.id = s.proposal_id
                 WHERE p.application_id = ? AND s.recusado = 1""")
            .param(applicationId)
            .query(ProposalRepository::mapSlot).list().stream()
            .map(ProposalSlot::toTimeSlot)
            .toList();
    }

    public int markSlotRefused(long slotId) {
        return jdbc.sql("UPDATE proposal_slot SET recusado = 1 WHERE id = ?").param(slotId).update();
    }

    public int markAllSlotsRefused(long proposalId) {
        return jdbc.sql("UPDATE proposal_slot SET recusado = 1 WHERE proposal_id = ?").param(proposalId).update();
    }

    public int updateStatus(long id, ProposalStatus from, ProposalStatus to) {
        return jdbc.sql("UPDATE proposal SET status = ? WHERE id = ? AND status = ?")
            .params(to.name(), id, from.name()).update();
    }

    /** Registra a resposta do candidato. Só funciona uma vez (exige status PENDENTE). */
    public int registerAnswer(long id, Long slotEscolhidoId, Instant agora) {
        return jdbc.sql("""
                UPDATE proposal SET status = 'RESPONDIDA', slot_escolhido_id = ?, respondida_em = ?
                 WHERE id = ? AND status = 'PENDENTE' AND expira_em > ?""")
            .params(slotEscolhidoId, Times.write(agora), id, Times.write(agora))
            .update();
    }

    public int expirePending(Instant agora) {
        return jdbc.sql("UPDATE proposal SET status = 'EXPIRADA' WHERE status = 'PENDENTE' AND expira_em <= ?")
            .param(Times.write(agora)).update();
    }

    public int cancelPendingForApplication(long applicationId) {
        return jdbc.sql("UPDATE proposal SET status = 'CANCELADA' WHERE application_id = ? AND status = 'PENDENTE'")
            .param(applicationId).update();
    }

    private static Proposal map(ResultSet rs, int row) throws SQLException {
        long slot = rs.getLong("slot_escolhido_id");
        Long slotEscolhido = rs.wasNull() ? null : slot;
        return new Proposal(
            rs.getLong("id"),
            rs.getLong("application_id"),
            rs.getString("token_hash"),
            ProposalStatus.valueOf(rs.getString("status")),
            slotEscolhido,
            Times.read(rs.getString("respondida_em")),
            Times.read(rs.getString("expira_em")),
            Times.read(rs.getString("criado_em")));
    }

    private static ProposalSlot mapSlot(ResultSet rs, int row) throws SQLException {
        return new ProposalSlot(
            rs.getLong("id"),
            rs.getLong("proposal_id"),
            rs.getString("entrevistador_id"),
            Times.read(rs.getString("inicio")),
            Times.read(rs.getString("fim")),
            rs.getInt("recusado") == 1);
    }
}
