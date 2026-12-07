package br.edu.sma.service.analysis;

/** Um modelo de análise do currículo. Outros modelos podem ser acrescentados implementando esta interface. */
public interface IScoreModel {
    String name();

    ScoreResult score(AnalysisInput input) throws ScoreException;
}
