package br.edu.sma.agents;

import jade.core.Agent;
import br.edu.sma.behaviours.resume.AnalyzeResumeBehaviour;

public class ResumeAnalysisAgent extends Agent {
    @Override
    protected void setup() {
        System.out.println("Agente de análise de currículos iniciado: " + getAID().getName());
        addBehaviour(new AnalyzeResumeBehaviour(this));
    }
}
