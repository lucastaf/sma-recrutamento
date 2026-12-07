package br.edu.sma.service.analysis;

import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import br.edu.sma.domain.Vacancy;

/**
 * Tenta o analisador principal e, se ele falhar (erro, recusa ou falta de credencial),
 * usa o secundário. Assim o sistema sempre funciona, mesmo sem acesso à LLM.
 */
public class FallbackResumeAnalyzer implements IResumeAnalyzer {
    private static final Logger log = LoggerFactory.getLogger(FallbackResumeAnalyzer.class);

    private final IResumeAnalyzer principal;
    private final IResumeAnalyzer reserva;

    public FallbackResumeAnalyzer(IResumeAnalyzer principal, IResumeAnalyzer reserva) {
        this.principal = principal;
        this.reserva = reserva;
    }

    @Override
    public String nome() {
        return principal.nome() + "+" + reserva.nome();
    }

    @Override
    public AnalysisOutcome analyze(Vacancy vaga, String textoCurriculo) throws ResumeAnalysisException {
        try {
            return principal.analyze(vaga, textoCurriculo);
        } catch (Exception e) {
            log.warn("Analisador '{}' falhou ({}); usando '{}'", principal.nome(), e.getMessage(), reserva.nome());
            AnalysisOutcome outcome = reserva.analyze(vaga, textoCurriculo);
            ResumeAnalysisResult r = outcome.resultado();
            List<String> atencao = new ArrayList<>(r.pontosAtencao());
            atencao.add("Análise por " + principal.nome() + " indisponível no momento (detalhes no log); foi usada a análise por " + reserva.nome() + ".");
            var anotado = new ResumeAnalysisResult(r.nome(), r.email(), r.telefone(), r.nota(), r.recomendacao(),
                r.resumo(), r.requisitosAtendidos(), r.requisitosFaltantes(), r.pontosFortes(), atencao);
            return new AnalysisOutcome(anotado, outcome.analisador(), outcome.modelo());
        }
    }
}
