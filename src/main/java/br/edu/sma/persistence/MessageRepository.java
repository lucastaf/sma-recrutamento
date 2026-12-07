package br.edu.sma.persistence;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Instant;
import java.util.List;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.stereotype.Repository;

import br.edu.sma.domain.CandidateMessage;
import br.edu.sma.domain.MessageDirection;
import br.edu.sma.domain.MessageStatus;
import br.edu.sma.domain.MessageType;

@Repository
public class MessageRepository {
    private final JdbcClient jdbc;

    public MessageRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    public long insert(long applicationId, MessageDirection direcao, MessageType tipo, String para, String assunto,
                       String corpo, MessageStatus status, String erro, Instant agora) {
        var keys = new GeneratedKeyHolder();
        jdbc.sql("""
                INSERT INTO message (application_id, direcao, tipo, para, assunto, corpo, status, erro, criado_em)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)""")
            .params(applicationId, direcao.name(), tipo.name(), para, assunto, corpo, status.name(), erro,
                Times.write(agora))
            .update(keys);
        return keys.getKey().longValue();
    }

    public List<CandidateMessage> findAll(Long applicationId) {
        if (applicationId == null) {
            return jdbc.sql("SELECT * FROM message ORDER BY id DESC").query(MessageRepository::map).list();
        }
        return jdbc.sql("SELECT * FROM message WHERE application_id = ? ORDER BY id DESC")
            .param(applicationId).query(MessageRepository::map).list();
    }

    private static CandidateMessage map(ResultSet rs, int row) throws SQLException {
        return new CandidateMessage(
            rs.getLong("id"),
            rs.getLong("application_id"),
            MessageDirection.valueOf(rs.getString("direcao")),
            MessageType.valueOf(rs.getString("tipo")),
            rs.getString("para"),
            rs.getString("assunto"),
            rs.getString("corpo"),
            MessageStatus.valueOf(rs.getString("status")),
            rs.getString("erro"),
            Times.read(rs.getString("criado_em")));
    }
}
