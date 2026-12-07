package br.edu.sma.service;

import br.edu.sma.exception.ConflictException;
import br.edu.sma.exception.PayloadTooLargeException;
import br.edu.sma.exception.ResourceNotFoundException;
import br.edu.sma.model.Candidate;
import br.edu.sma.model.CandidateStatus;
import br.edu.sma.model.Opening;
import br.edu.sma.model.Requisite;
import br.edu.sma.repository.CandidateRepository;
import br.edu.sma.repository.OpeningRepository;
import br.edu.sma.storage.StorageService;
import br.edu.sma.support.SmaClock;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.text.Normalizer;
import java.util.List;
import java.util.regex.Pattern;

/** Regras de candidatura: validação do envio, armazenamento do PDF e consultas. */
@Service
public class CandidateService {
    public static final long MAX_PDF_BYTES = 2L * 1024 * 1024;
    private static final Pattern EMAIL = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");
    private static final byte[] PDF_MAGIC = "%PDF".getBytes(StandardCharsets.US_ASCII);

    private final CandidateRepository candidates;
    private final OpeningRepository openings;
    private final StorageService storage;
    private final SmaClock clock;

    public CandidateService(CandidateRepository candidates, OpeningRepository openings,
                            StorageService storage, SmaClock clock) {
        this.candidates = candidates;
        this.openings = openings;
        this.storage = storage;
        this.clock = clock;
    }

    /**
     * Valida a candidatura, cria o registro (para obter o id) e salva o PDF como {@code {id}_{nome}} no MinIO.
     * Se o upload falhar, a transação inteira é revertida.
     */
    @Transactional
    public Candidate apply(Integer openingId, String name, String email, MultipartFile file) {
        String cleanName = name == null ? "" : name.strip();
        String cleanEmail = email == null ? "" : email.strip();
        if (cleanName.isEmpty() || cleanName.length() > 255) {
            throw new IllegalArgumentException("Informe o nome do candidato (até 255 caracteres).");
        }
        if (cleanEmail.length() > 255 || !EMAIL.matcher(cleanEmail).matches()) {
            throw new IllegalArgumentException("Informe um e-mail válido.");
        }
        byte[] pdf = readPdf(file);

        Opening opening = openings.findById(openingId)
                .orElseThrow(() -> new ResourceNotFoundException("Vaga não encontrada: " + openingId));
        if (!opening.isOpen()) {
            throw new ConflictException("A vaga está fechada e não aceita novos currículos.");
        }
        if (opening.getRequisites().stream().mapToInt(Requisite::getWeight).sum() <= 0) {
            throw new IllegalArgumentException("A vaga precisa de requisitos com soma de pesos maior que zero.");
        }

        Candidate candidate = new Candidate();
        candidate.setOpening(opening);
        candidate.setName(cleanName);
        candidate.setEmail(cleanEmail);
        candidate.setCurriculumPath("pendente");
        candidate.setAppliedAt(clock.now());
        candidate.setStatus(CandidateStatus.EM_ANDAMENTO);
        candidates.saveAndFlush(candidate);

        String key = candidate.getId() + "_" + objectName(cleanName);
        storage.put(key, pdf, "application/pdf");
        candidate.setCurriculumPath(key);
        return candidate;
    }

    @Transactional(readOnly = true)
    public Candidate get(Integer id) {
        Candidate candidate = candidates.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Candidatura não encontrada: " + id));
        candidate.getOpening().getTitle();
        return candidate;
    }

    @Transactional(readOnly = true)
    public List<Candidate> listByOpening(Integer openingId) {
        if (!openings.existsById(openingId)) {
            throw new ResourceNotFoundException("Vaga não encontrada: " + openingId);
        }
        return candidates.findByOpeningIdOrderByAppliedAtDesc(openingId);
    }

    public byte[] curriculum(Integer id) {
        return storage.get(get(id).getCurriculumPath());
    }

    /** Encerra o fluxo autônomo da candidatura. Idempotente. */
    @Transactional
    public void complete(Integer id) {
        candidates.findById(id).ifPresent(c -> c.setStatus(CandidateStatus.CONCLUIDO));
    }

    private byte[] readPdf(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Envie o currículo em PDF.");
        }
        if (file.getSize() > MAX_PDF_BYTES) {
            throw new PayloadTooLargeException("O PDF excede o limite de 2 MB.");
        }
        byte[] content;
        try {
            content = file.getBytes();
        } catch (IOException e) {
            throw new IllegalArgumentException("Não foi possível ler o arquivo enviado.");
        }
        boolean pdf = content.length >= PDF_MAGIC.length
                && java.util.Arrays.equals(java.util.Arrays.copyOf(content, PDF_MAGIC.length), PDF_MAGIC);
        if (!pdf) {
            throw new IllegalArgumentException("O arquivo enviado não é um PDF válido.");
        }
        return content;
    }

    /** Nome do candidato seguro para uso em nome de objeto: sem acentos, espaços viram '-'. */
    static String objectName(String name) {
        String ascii = Normalizer.normalize(name, Normalizer.Form.NFD).replaceAll("\\p{M}", "");
        String safe = ascii.replaceAll("[^A-Za-z0-9]+", "-").replaceAll("^-+|-+$", "");
        return safe.isEmpty() ? "candidato" : safe;
    }
}
