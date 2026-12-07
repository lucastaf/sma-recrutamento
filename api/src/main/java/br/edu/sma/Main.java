package br.edu.sma;

import jade.core.Profile;
import jade.core.ProfileImpl;
import jade.core.Runtime;
import jade.wrapper.AgentContainer;

public class Main {
    public static void main(String[] args) throws Exception {
        Runtime runtime = Runtime.instance();

        Profile profile = new ProfileImpl();
        profile.setParameter(Profile.GUI, "true");

        AgentContainer container = runtime.createMainContainer(profile);

        container.createNewAgent(
            "resume",
            br.edu.sma.agents.ResumeAnalysisAgent.class.getName(),
            null
        ).start();

        container.createNewAgent(
            "scheduling",
            br.edu.sma.agents.InterviewSchedulingAgent.class.getName(),
            null
        ).start();

        container.createNewAgent(
            "communication",
            br.edu.sma.agents.CandidateCommunicationAgent.class.getName(),
            null
        ).start();

        System.out.println("Container JADE iniciado com os três agentes.");
    }
}
