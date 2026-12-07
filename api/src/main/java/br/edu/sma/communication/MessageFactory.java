package br.edu.sma.communication;

import jade.core.AID;
import jade.lang.acl.ACLMessage;

/** Cria mensagens ACL usadas no fluxo inicial de agendamento. */
public final class MessageFactory {
    private MessageFactory() {
    }

    public static ACLMessage interviewRequest(AID receiver, String content) {
        ACLMessage message = new ACLMessage(ACLMessage.REQUEST);
        message.addReceiver(receiver);
        message.setConversationId(ConversationProtocol.INTERVIEW_REQUEST);
        message.setContent(content);
        return message;
    }

    public static ACLMessage interviewResponse(ACLMessage request, String content) {
        ACLMessage response = request.createReply();
        response.setPerformative(ACLMessage.INFORM);
        response.setContent(content);
        return response;
    }
}
