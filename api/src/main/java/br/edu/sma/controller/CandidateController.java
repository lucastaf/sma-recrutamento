package br.edu.sma.controller;

import br.edu.sma.dto.CandidateDetail;
import br.edu.sma.dto.CandidateListItem;
import br.edu.sma.dto.CandidateSummary;
import br.edu.sma.jade.ExtractionGateway;
import br.edu.sma.model.Candidate;
import br.edu.sma.service.CandidateService;
import br.edu.sma.service.QueryService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.net.URI;
import java.util.List;

@RestController
public class CandidateController {
    private final CandidateService candidateService;
    private final QueryService queryService;
    private final ExtractionGateway gateway;

    public CandidateController(CandidateService candidateService, QueryService queryService, ExtractionGateway gateway) {
        this.candidateService = candidateService;
        this.queryService = queryService;
        this.gateway = gateway;
    }

    /**
     * Recebe a candidatura. A API só valida e guarda o PDF; o restante do fluxo (extração, análise, agendamento,
     * e-mail) acontece de forma assíncrona entre os agentes, por isso a resposta é 202 Accepted.
     */
    @PostMapping(value = "/openings/{openingId}/candidates", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<CandidateSummary> apply(
            @PathVariable Integer openingId,
            @RequestParam String name,
            @RequestParam String email,
            @RequestParam("file") MultipartFile file) {
        Candidate candidate = candidateService.apply(openingId, name, email, file);
        gateway.submit(candidate.getId());
        CandidateSummary summary = new CandidateSummary(candidate.getId(), openingId, candidate.getName(),
                candidate.getEmail(), candidate.getStatus(), candidate.getAppliedAt());
        return ResponseEntity.accepted().location(URI.create("/candidates/" + candidate.getId())).body(summary);
    }

    @GetMapping("/openings/{openingId}/candidates")
    public List<CandidateListItem> list(@PathVariable Integer openingId) {
        return queryService.listCandidates(openingId);
    }

    @GetMapping("/candidates/{id}")
    public CandidateDetail get(@PathVariable Integer id) {
        return queryService.candidateDetail(id);
    }

    @GetMapping("/candidates/{id}/curriculum")
    public ResponseEntity<byte[]> curriculum(@PathVariable Integer id) {
        byte[] pdf = candidateService.curriculum(id);
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"curriculo-" + id + ".pdf\"")
                .header("X-Content-Type-Options", "nosniff")
                .body(pdf);
    }
}
