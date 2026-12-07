package br.edu.sma.agents.messaging;

import br.edu.sma.agents.AgentNames;
import br.edu.sma.notification.NotificationType;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jade.core.AID;
import jade.lang.acl.ACLMessage;

/** Cria e lê mensagens ACL com conteúdo JSON validado. */
public final class AclMessages {
    private static final ObjectMapper JSON = new ObjectMapper();
    private static final String LANGUAGE = "application/json";

    private AclMessages() {
    }

    public static ACLMessage to(String receiver, int performative, String conversationId, Object payload) {
        ACLMessage message = new ACLMessage(performative);
        message.addReceiver(new AID(receiver, AID.ISLOCALNAME));
        message.setConversationId(conversationId);
        message.setLanguage(LANGUAGE);
        message.setContent(write(payload));
        return message;
    }

    public static ACLMessage reply(ACLMessage request, int performative, Object payload) {
        ACLMessage reply = request.createReply();
        reply.setPerformative(performative);
        reply.setLanguage(LANGUAGE);
        reply.setContent(write(payload));
        return reply;
    }

    public static ACLMessage notification(int candidateId, NotificationType type) {
        return to(AgentNames.COMMUNICATION, ACLMessage.INFORM, Conversations.CANDIDATE_NOTIFICATION,
                new Payloads.NotificationRequest(candidateId, type));
    }

    public static <T> T read(ACLMessage message, Class<T> type) {
        try {
            return JSON.readValue(message.getContent(), type);
        } catch (JsonProcessingException | IllegalArgumentException exception) {
            throw new IllegalArgumentException("Conteúdo ACL inválido em " + message.getConversationId()
                    + ": " + message.getContent(), exception);
        }
    }

    private static String write(Object payload) {
        try {
            return JSON.writeValueAsString(payload);
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("Falha ao serializar conteúdo ACL", exception);
        }
    }
}
