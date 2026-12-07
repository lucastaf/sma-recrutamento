package br.edu.sma.service;

import java.time.Clock;
import java.util.Optional;
import java.util.regex.Pattern;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.edu.sma.domain.Analysis;
import br.edu.sma.domain.ApplicationStatus;
import br.edu.sma.domain.JobApplication;
import br.edu.sma.domain.Recommendation;
import br.edu.sma.domain.Vacancy;
import br.edu.sma.persistence.AnalysisRepository;
import br.edu.sma.persistence.ApplicationRepository;
import br.edu.sma.service.analysis.AnalysisOutcome;
import br.edu.sma.service.analysis.ResumeAnalysisResult;

/** Operações do agente de análise sobre o ambiente. */
@Service
public class AnalysisService {
    private static final Pattern EMAIL = Pattern.compile("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$");

    private final ApplicationService applicationService;
    private final VacancyService vacancyService;
    private final ApplicationRepository applications;
    private final AnalysisRepository analyses;
    private final Clock clock;

    public AnalysisService(ApplicationService applicationService, VacancyService vacancyService,
                           ApplicationRepository applications, AnalysisRepository analyses, Clock clock) {
        this.applicationService = applicationService;
        this.vacancyService = vacancyService;
        this.applications = applications;
        this.analyses = analyses;
        this.clock = clock;
    }

    public record AnalysisTask(JobApplication candidatura, Vacancy vaga) {
    }

    /**
     * Coloca a candidatura em análise. Retorna vazio se ela já foi analisada (pedido repetido).
     * EM_ANALISE é aceito para retomar análises interrompidas por uma queda da aplicação.
     */
    @Transactional
    public Optional<AnalysisTask> iniciar(long applicationId) {
        JobApplication app = applicationService.buscar(applicationId);
        switch (app.status()) {
            case RECEBIDO, ERRO_ANALISE -> applicationService.transition(applicationId, app.status(), ApplicationStatus.EM_ANALISE);
            case EM_ANALISE -> { }
            default -> {
                return Optional.empty();
            }
        }
        return Optional.of(new AnalysisTask(app, vacancyService.buscar(app.vacancyId())));
    }

    @Transactional
    public Analysis salvar(long applicationId, AnalysisOutcome outcome) {
        ResumeAnalysisResult r = outcome.resultado();
        Analysis analysis = new Analysis(applicationId, r.nota(), Recommendation.parse(r.recomendacao(), r.nota()),
            r.resumo() == null ? "" : r.resumo(), r.requisitosAtendidos(), r.requisitosFaltantes(),
            r.pontosFortes(), r.pontosAtencao(), outcome.analisador(), outcome.modelo(), clock.instant());
        analyses.save(analysis);
        String email = r.email() != null && EMAIL.matcher(r.email().trim()).matches() ? r.email().trim() : null;
        applications.updateContactData(applicationId, blankToNull(r.nome()), email, blankToNull(r.telefone()),
            clock.instant());
        applicationService.transition(applicationId, ApplicationStatus.EM_ANALISE, ApplicationStatus.ANALISADO);
        return analysis;
    }

    @Transactional
    public void marcarErro(long applicationId) {
        applicationService.transition(applicationId, ApplicationStatus.EM_ANALISE, ApplicationStatus.ERRO_ANALISE);
    }

    private static String blankToNull(String s) {
        return s == null || s.isBlank() ? null : s.trim();
    }
}
