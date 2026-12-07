package br.edu.sma.candidate;

import br.edu.sma.candidate.CandidateDtos.ApplicationForm;
import br.edu.sma.candidate.CandidateDtos.CandidateDetail;
import br.edu.sma.candidate.CandidateDtos.CandidateSummary;
import jakarta.validation.Valid;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api")
public class CandidateController {
    private final CandidateService candidateService;

    public CandidateController(CandidateService candidateService) {
        this.candidateService = candidateService;
    }

    @GetMapping("/openings/{openingId}/candidates")
    public List<CandidateSummary> list(@PathVariable Integer openingId) {
        return candidateService.listByOpening(openingId);
    }

    /** 202: a candidatura foi aceita e o processamento dos agentes segue em segundo plano. */
    @PostMapping(path = "/openings/{openingId}/candidates", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<CandidateSummary> apply(@PathVariable Integer openingId,
                                                  @Valid @ModelAttribute ApplicationForm form) {
        return ResponseEntity.accepted().body(candidateService.apply(openingId, form));
    }

    @GetMapping("/candidates/{candidateId}")
    public CandidateDetail detail(@PathVariable Integer candidateId) {
        return candidateService.detail(candidateId);
    }

    @GetMapping("/candidates/{candidateId}/resume")
    public ResponseEntity<byte[]> resume(@PathVariable Integer candidateId) {
        byte[] pdf = candidateService.resumePdf(candidateId);
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.inline().filename("curriculo-" + candidateId + ".pdf").build().toString())
                .body(pdf);
    }
}
