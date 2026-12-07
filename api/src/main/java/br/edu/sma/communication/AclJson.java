package br.edu.sma.communication;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import jade.lang.acl.ACLMessage;

/** O conteúdo das mensagens ACL é JSON, legível no Sniffer do JADE. */
public final class AclJson {
    private static final ObjectMapper MAPPER = new ObjectMapper()
        .registerModule(new JavaTimeModule())
        .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
        .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);

    private AclJson() {
    }

    public static String write(Object payload) {
        try {
            return MAPPER.writeValueAsString(payload);
        } catch (JsonProcessingException e) {
            throw new IllegalArgumentException("Conteúdo ACL inválido", e);
        }
    }

    public static <T> T read(ACLMessage message, Class<T> type) {
        try {
            return MAPPER.readValue(message.getContent(), type);
        } catch (JsonProcessingException e) {
            throw new IllegalArgumentException("Conteúdo ACL inválido: " + message.getContent(), e);
        }
    }
}
