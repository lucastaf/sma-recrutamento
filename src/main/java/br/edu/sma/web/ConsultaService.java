package br.edu.sma.web;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import br.edu.sma.domain.Analysis;
import br.edu.sma.domain.JobApplication;
import br.edu.sma.domain.ProposalSlot;
import br.edu.sma.domain.Vacancy;
import br.edu.sma.persistence.AnalysisRepository;
import br.edu.sma.persistence.ApplicationRepository;
import br.edu.sma.persistence.InterviewRepository;
import br.edu.sma.persistence.MessageRepository;
import br.edu.sma.persistence.ProposalRepository;
import br.edu.sma.persistence.VacancyRepository;
import br.edu.sma.service.scheduling.IInterviewerCalendar;
import br.edu.sma.web.dto.AgendamentosDto;
import br.edu.sma.web.dto.AnaliseDto;
import br.edu.sma.web.dto.CandidaturaDto;
import br.edu.sma.web.dto.EntrevistaDto;
import br.edu.sma.web.dto.HorarioDto;
import br.edu.sma.web.dto.MensagemDto;
import br.edu.sma.web.dto.PropostaDto;

/** Monta as visões de leitura da API a partir do estado do ambiente. */
@Service
public class ConsultaService {
    private final VacancyRepository vacancies;
    private final ApplicationRepository applications;
    private final AnalysisRepository analyses;
    private final ProposalRepository proposals;
    private final InterviewRepository interviews;
    private final MessageRepository messages;
    private final IInterviewerCalendar calendar;

    public ConsultaService(VacancyRepository vacancies, ApplicationRepository applications, AnalysisRepository analyses,
                           ProposalRepository proposals, InterviewRepository interviews, MessageRepository messages,
                           IInterviewerCalendar calendar) {
        this.vacancies = vacancies;
        this.applications = applications;
        this.analyses = analyses;
        this.proposals = proposals;
        this.interviews = interviews;
        this.messages = messages;
        this.calendar = calendar;
    }

    /** Candidaturas com análise, ordenadas pela nota (maior primeiro; sem análise por último). */
    public List<CandidaturaDto> candidaturas(Long vagaId) {
        Map<Long, String> titulos = titulos();
        Map<Long, Analysis> analisePorId = analyses.findAll().stream()
            .collect(Collectors.toMap(Analysis::applicationId, Function.identity()));
        return applications.findAll(vagaId).stream()
            .map(app -> {
                Analysis a = analisePorId.get(app.id());
                return new CandidaturaDto(app.id(), app.vacancyId(), titulos.get(app.vacancyId()), app.arquivoNome(),
                    app.nome(), app.email(), app.telefone(), app.status().name(), app.criadoEm(), app.atualizadoEm(),
                    a == null ? null : AnaliseDto.of(a));
            })
            .sorted(Comparator.comparing((CandidaturaDto c) -> c.analise() == null ? -1 : c.analise().nota())
                .reversed().thenComparing(CandidaturaDto::id, Comparator.reverseOrder()))
            .toList();
    }

    public AgendamentosDto agendamentos() {
        Map<Long, String> titulos = titulos();
        Map<Long, JobApplication> apps = applications.findAll(null).stream()
            .collect(Collectors.toMap(JobApplication::id, Function.identity()));

        List<EntrevistaDto> entrevistas = interviews.findAll().stream()
            .map(i -> {
                JobApplication app = apps.get(i.applicationId());
                return new EntrevistaDto(i.id(), i.applicationId(), app.nomeOuArquivo(), titulos.get(app.vacancyId()),
                    calendar.nome(i.entrevistadorId()), i.inicio(), i.fim(), i.status().name(), i.lembreteEnviado());
            })
            .toList();

        List<PropostaDto> propostas = proposals.findAll().stream()
            .map(p -> {
                JobApplication app = apps.get(p.applicationId());
                List<HorarioDto> horarios = proposals.findSlots(p.id()).stream().map(this::horario).toList();
                return new PropostaDto(p.id(), p.applicationId(), app.nomeOuArquivo(), titulos.get(app.vacancyId()),
                    p.expirada(java.time.Instant.now()) ? "EXPIRADA" : p.status().name(), p.expiraEm(), p.criadoEm(),
                    p.respondidaEm(), p.slotEscolhidoId(), horarios);
            })
            .toList();
        return new AgendamentosDto(entrevistas, propostas);
    }

    public List<MensagemDto> mensagens(Long candidaturaId) {
        Map<Long, JobApplication> apps = applications.findAll(null).stream()
            .collect(Collectors.toMap(JobApplication::id, Function.identity()));
        return messages.findAll(candidaturaId).stream()
            .map(m -> new MensagemDto(m.id(), m.applicationId(), apps.get(m.applicationId()).nomeOuArquivo(),
                m.direcao().name(), m.tipo().name(), m.para(), m.assunto(), m.corpo(), m.status().name(), m.erro(),
                m.criadoEm()))
            .toList();
    }

    public HorarioDto horario(ProposalSlot s) {
        return new HorarioDto(s.id(), calendar.nome(s.entrevistadorId()), s.inicio(), s.fim(), s.recusado());
    }

    private Map<Long, String> titulos() {
        return vacancies.findAll().stream().collect(Collectors.toMap(Vacancy::id, Vacancy::titulo));
    }
}
