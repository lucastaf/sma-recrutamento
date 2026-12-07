package br.edu.sma.service;

import java.time.Clock;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.edu.sma.domain.JobApplication;
import br.edu.sma.domain.Proposal;
import br.edu.sma.domain.ProposalSlot;
import br.edu.sma.domain.ProposalStatus;
import br.edu.sma.domain.Vacancy;
import br.edu.sma.persistence.ProposalRepository;
import br.edu.sma.security.TokenService;
import br.edu.sma.service.exception.GoneException;
import br.edu.sma.service.exception.InvalidInputException;
import br.edu.sma.service.exception.NotFoundException;

/**
 * Validação do link de resposta do candidato: busca pelo hash do token, rejeita links expirados ou já usados
 * e garante uso único. A resposta em si é processada pelos agentes.
 */
@Service
public class CandidateReplyService {
    private final ProposalRepository proposals;
    private final ApplicationService applicationService;
    private final VacancyService vacancyService;
    private final TokenService tokens;
    private final Clock clock;

    public CandidateReplyService(ProposalRepository proposals, ApplicationService applicationService,
                                 VacancyService vacancyService, TokenService tokens, Clock clock) {
        this.proposals = proposals;
        this.applicationService = applicationService;
        this.vacancyService = vacancyService;
        this.tokens = tokens;
        this.clock = clock;
    }

    public record ReplyView(Proposal proposta, JobApplication candidatura, Vacancy vaga, List<ProposalSlot> horarios) {
    }

    public ReplyView consultar(String token) {
        Proposal proposta = proposalValida(token);
        JobApplication app = applicationService.buscar(proposta.applicationId());
        return new ReplyView(proposta, app, vacancyService.buscar(app.vacancyId()),
            proposals.findSlots(proposta.id()));
    }

    /** Registra a resposta (uso único). slotId nulo significa "nenhum horário serve". */
    @Transactional
    public Proposal responder(String token, Long slotId) {
        Proposal proposta = proposalValida(token);
        if (slotId != null && proposals.findSlots(proposta.id()).stream().noneMatch(s -> s.id() == slotId)) {
            throw new InvalidInputException("O horário escolhido não pertence a esta proposta.");
        }
        if (proposals.registerAnswer(proposta.id(), slotId, clock.instant()) == 0) {
            throw new GoneException("Este link já foi utilizado ou expirou.");
        }
        return proposta;
    }

    private Proposal proposalValida(String token) {
        if (token == null || token.isBlank() || token.length() > 100) {
            throw new NotFoundException("Link inválido.");
        }
        Proposal proposta = proposals.findByTokenHash(tokens.hash(token))
            .orElseThrow(() -> new NotFoundException("Link inválido."));
        if (proposta.status() != ProposalStatus.PENDENTE || proposta.expirada(clock.instant())) {
            throw new GoneException("Este link já foi utilizado ou expirou.");
        }
        return proposta;
    }
}
