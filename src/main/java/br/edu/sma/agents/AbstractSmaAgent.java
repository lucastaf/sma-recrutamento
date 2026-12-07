package br.edu.sma.agents;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import br.edu.sma.jade.AgentContext;
import jade.core.AID;
import jade.core.Agent;
import jade.core.behaviours.Behaviour;
import jade.core.behaviours.ThreadedBehaviourFactory;
import jade.domain.DFService;
import jade.domain.FIPAAgentManagement.DFAgentDescription;
import jade.domain.FIPAAgentManagement.ServiceDescription;
import jade.domain.FIPAException;
import jade.lang.acl.ACLMessage;

/**
 * Base dos agentes do SMA: registro do papel no DF ao iniciar, descoberta de outros agentes
 * pelo tipo de serviço e behaviours em thread dedicada para operações que bloqueiam (LLM, SMTP).
 */
public abstract class AbstractSmaAgent extends Agent {
    protected final Logger log = LoggerFactory.getLogger(getClass());
    private final ThreadedBehaviourFactory threads = new ThreadedBehaviourFactory();
    private final Map<AgentRole, AID> conhecidos = new ConcurrentHashMap<>();

    /** Papel que este agente desempenha (registrado no DF). */
    protected abstract AgentRole role();

    /** Adiciona os behaviours do agente. */
    protected abstract void configureBehaviours();

    @Override
    protected final void setup() {
        registerInDf();
        configureBehaviours();
        log.info("Agente {} iniciado com o papel '{}'", getLocalName(), role().serviceType());
    }

    @Override
    protected void takeDown() {
        threads.interrupt();
        try {
            DFService.deregister(this);
        } catch (FIPAException e) {
            log.debug("Falha ao remover {} do DF: {}", getLocalName(), e.getMessage());
        }
    }

    public Logger log() {
        return log;
    }

    /** Serviços do ambiente (banco, LLM, e-mail) publicados pelo Spring. */
    public AgentContext.AgentServices services() {
        return AgentContext.get();
    }

    /** Roda o behaviour numa thread própria, sem travar os demais behaviours do agente. */
    protected void addThreadedBehaviour(Behaviour behaviour) {
        addBehaviour(threads.wrap(behaviour));
    }

    /** Envia a mensagem ao agente que desempenha o papel informado (descoberto pelo DF). */
    public void sendTo(AgentRole destino, ACLMessage message) {
        message.addReceiver(findAgent(destino));
        send(message);
    }

    /** Busca no DF (Páginas Amarelas) um agente com o tipo de serviço do papel. */
    public AID findAgent(AgentRole destino) {
        AID cached = conhecidos.get(destino);
        if (cached != null) {
            return cached;
        }
        DFAgentDescription template = new DFAgentDescription();
        ServiceDescription sd = new ServiceDescription();
        sd.setType(destino.serviceType());
        template.addServices(sd);
        for (int tentativa = 1; tentativa <= 10; tentativa++) {
            try {
                DFAgentDescription[] encontrados = DFService.search(this, template);
                if (encontrados.length > 0) {
                    AID aid = encontrados[0].getName();
                    conhecidos.put(destino, aid);
                    return aid;
                }
            } catch (FIPAException e) {
                log.warn("Erro ao consultar o DF: {}", e.getMessage());
            }
            try {
                Thread.sleep(300);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
        throw new IllegalStateException("Nenhum agente com o serviço '" + destino.serviceType() + "' no DF");
    }

    private void registerInDf() {
        DFAgentDescription dfd = new DFAgentDescription();
        dfd.setName(getAID());
        ServiceDescription sd = new ServiceDescription();
        sd.setType(role().serviceType());
        sd.setName(getLocalName() + "-" + role().serviceType());
        sd.addOntologies(br.edu.sma.communication.ConversationProtocol.ONTOLOGY);
        sd.addLanguages(br.edu.sma.communication.ConversationProtocol.LANGUAGE);
        dfd.addServices(sd);
        try {
            DFService.register(this, dfd);
        } catch (FIPAException e) {
            throw new IllegalStateException("Falha ao registrar " + getLocalName() + " no DF", e);
        }
    }
}
