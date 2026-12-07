package br.edu.sma.service.analysis;

import br.edu.sma.domain.Vacancy;

/**
 * Estratégia de análise de currículos usada pelo agente de análise.
 * Novas implementações (outro modelo de LLM, por exemplo) só precisam implementar esta interface.
 */
public interface IResumeAnalyzer {

    /** Nome curto do analisador, gravado junto com a análise (ex.: "claude", "palavras-chave"). */
    String nome();

    AnalysisOutcome analyze(Vacancy vaga, String textoCurriculo) throws ResumeAnalysisException;
}
