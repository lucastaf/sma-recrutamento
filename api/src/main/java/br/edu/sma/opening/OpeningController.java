package br.edu.sma.opening;

import br.edu.sma.opening.OpeningDtos.OpeningDetail;
import br.edu.sma.opening.OpeningDtos.OpeningInput;
import br.edu.sma.opening.OpeningDtos.OpeningStatusInput;
import br.edu.sma.opening.OpeningDtos.OpeningSummary;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/openings")
public class OpeningController {
    private final OpeningService openingService;

    public OpeningController(OpeningService openingService) {
        this.openingService = openingService;
    }

    @GetMapping
    public List<OpeningSummary> list() {
        return openingService.list();
    }

    @PostMapping
    public ResponseEntity<OpeningDetail> create(@Valid @RequestBody OpeningInput input) {
        OpeningDetail created = openingService.create(input);
        return ResponseEntity.created(URI.create("/api/openings/" + created.id())).body(created);
    }

    @GetMapping("/{openingId}")
    public OpeningDetail get(@PathVariable Integer openingId) {
        return openingService.get(openingId);
    }

    @PutMapping("/{openingId}")
    public OpeningDetail update(@PathVariable Integer openingId, @Valid @RequestBody OpeningInput input) {
        return openingService.update(openingId, input);
    }

    @PatchMapping("/{openingId}/status")
    public OpeningDetail setStatus(@PathVariable Integer openingId, @Valid @RequestBody OpeningStatusInput input) {
        return openingService.setOpen(openingId, input.open());
    }

    @DeleteMapping("/{openingId}")
    public ResponseEntity<Void> delete(@PathVariable Integer openingId) {
        openingService.delete(openingId);
        return ResponseEntity.noContent().build();
    }
}
