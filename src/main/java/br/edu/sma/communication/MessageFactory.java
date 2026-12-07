package br.edu.sma.communication;

import jade.lang.acl.ACLMessage;

/** Cria as mensagens ACL da aplicação (conteúdo JSON, ontologia e conversationId preenchidos). */
public final class MessageFactory {
    private MessageFactory() {
    }

    public static ACLMessage request(String conversationId, Object payload) {
        return message(ACLMessage.REQUEST, conversationId, payload);
    }

    public static ACLMessage message(int performative, String conversationId, Object payload) {
        ACLMessage message = new ACLMessage(performative);
        message.setConversationId(conversationId);
        message.setOntology(ConversationProtocol.ONTOLOGY);
        message.setLanguage(ConversationProtocol.LANGUAGE);
        message.setContent(AclJson.write(payload));
        return message;
    }

    /** Resposta à mensagem recebida, mantendo conversationId e in-reply-to. */
    public static ACLMessage reply(ACLMessage original, int performative, Object payload) {
        ACLMessage reply = original.createReply();
        reply.setPerformative(performative);
        reply.setOntology(ConversationProtocol.ONTOLOGY);
        reply.setLanguage(ConversationProtocol.LANGUAGE);
        reply.setContent(AclJson.write(payload));
        return reply;
    }
}
