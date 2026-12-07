package br.edu.sma.service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import br.edu.sma.config.SmaProperties;
import br.edu.sma.domain.ApplicationStatus;
import br.edu.sma.domain.JobApplication;
import br.edu.sma.persistence.ApplicationRepository;
import br.edu.sma.persistence.ProposalRepository;
import br.edu.sma.service.analysis.ITextExtractor;
import br.edu.sma.service.analysis.ResumeAnalysisException;
import br.edu.sma.service.analysis.TextExtractorRegistry;
import br.edu.sma.service.exception.ConflictException;
import br.edu.sma.service.exception.InvalidInputException;
import br.edu.sma.service.exception.NotFoundException;

/** Candidaturas: upload do currículo e transições de status (sempre validadas). */
@Service
public class ApplicationService {
    private final ApplicationRepository applications;
    private final ProposalRepository proposals;
    private final VacancyService vacancyService;
    private final TextExtractorRegistry extractors;
    private final SmaProperties properties;
    private final Clock clock;

    public ApplicationService(ApplicationRepository applications, ProposalRepository proposals,
                              VacancyService vacancyService, TextExtractorRegistry extractors,
                              SmaProperties properties, Clock clock) {
        this.applications = applications;
        this.proposals = proposals;
        this.vacancyService = vacancyService;
        this.extractors = extractors;
        this.properties = properties;
        this.clock = clock;
    }

    /** Valida o arquivo, guarda com nome interno aleatório, extrai o texto e cria a candidatura (RECEBIDO). */
    public JobApplication registrarUpload(long vacancyId, MultipartFile arquivo) {
        vacancyService.buscar(vacancyId);
        String nomeOriginal = arquivo.getOriginalFilename() == null ? "curriculo" : Path.of(arquivo.getOriginalFilename())
            .getFileName().toString();
        ITextExtractor extractor = extractors.forFileName(nomeOriginal).orElseThrow(() ->
            new InvalidInputException("Formato não aceito. Envie " + String.join(" ou ", extractors.extensoesAceitas()) + "."));
        byte[] conteudo;
        try {
            conteudo = arquivo.getBytes();
        } catch (IOException e) {
            throw new InvalidInputException("Não foi possível ler o arquivo.");
        }
        if (conteudo.length == 0) {
            throw new InvalidInputException("Arquivo vazio.");
        }
        if (!extractor.conteudoValido(conteudo)) {
            throw new InvalidInputException("O conteúdo do arquivo não corresponde à extensão ." + extractor.extensao() + ".");
        }
        String texto;
        try {
            texto = extractor.extrair(conteudo);
        } catch (ResumeAnalysisException e) {
            throw new InvalidInputException(e.getMessage());
        }
        if (texto.isBlank()) {
            throw new InvalidInputException("Não foi encontrado texto no arquivo (PDF escaneado?).");
        }
        String armazenado = UUID.randomUUID() + "." + extractor.extensao();
        try {
            Files.write(properties.uploadsPath().resolve(armazenado), conteudo);
        } catch (IOException e) {
            throw new IllegalStateException("Falha ao salvar o arquivo", e);
        }
        long id = applications.insert(vacancyId, nomeOriginal, armazenado, texto, clock.instant());
        return buscar(id);
    }

    public JobApplication buscar(long id) {
        return applications.findById(id).orElseThrow(() -> new NotFoundException("Candidatura " + id + " não encontrada."));
    }

    public List<JobApplication> listar(Long vacancyId) {
        return applications.findAll(vacancyId);
    }

    public List<JobApplication> listarPorStatus(Collection<ApplicationStatus> statuses) {
        return applications.findByStatus(statuses);
    }

    public Path arquivo(JobApplication app) {
        return properties.uploadsPath().resolve(app.arquivoArmazenado());
    }

    public String contentType(JobApplication app) {
        return extractors.forFileName(app.arquivoArmazenado()).map(ITextExtractor::contentType)
            .orElse("application/octet-stream");
    }

    /** Muda o status apenas se a transição é válida e o status atual ainda é o esperado. */
    @Transactional
    public void transition(long id, ApplicationStatus from, ApplicationStatus to) {
        if (!from.canTransitionTo(to)) {
            throw new IllegalStateException("Transição inválida: " + from + " → " + to);
        }
        if (applications.updateStatus(id, from, to, clock.instant()) == 0) {
            JobApplication atual = buscar(id);
            throw new ConflictException("A candidatura está em " + atual.status() + " (esperado " + from + ").");
        }
    }

    /** Decisão do RH (executada pelo agente portal): ANALISADO → SELECIONADO. Idempotente para SELECIONADO. */
    @Transactional
    public void selecionar(long id) {
        JobApplication app = buscar(id);
        if (app.status() == ApplicationStatus.ANALISADO) {
            transition(id, ApplicationStatus.ANALISADO, ApplicationStatus.SELECIONADO);
        } else if (app.status() != ApplicationStatus.SELECIONADO) {
            throw new ConflictException("Só é possível selecionar candidaturas analisadas (atual: " + app.status() + ").");
        }
    }

    /** Decisão do RH (executada pelo agente portal): ANALISADO/SELECIONADO → REJEITADO. */
    @Transactional
    public void rejeitar(long id) {
        JobApplication app = buscar(id);
        if (app.status() != ApplicationStatus.ANALISADO && app.status() != ApplicationStatus.SELECIONADO) {
            throw new ConflictException("Só é possível rejeitar candidaturas analisadas ou selecionadas (atual: "
                + app.status() + ").");
        }
        proposals.cancelPendingForApplication(id);
        transition(id, app.status(), ApplicationStatus.REJEITADO);
    }
}
