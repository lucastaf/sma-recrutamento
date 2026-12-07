package br.edu.sma.controller;

import br.edu.sma.dto.CreateOpeningRequest;
import br.edu.sma.dto.OpeningDetailResponse;
import br.edu.sma.dto.OpeningListItem;
import br.edu.sma.dto.PatchOpeningRequest;
import br.edu.sma.dto.RequisiteInput;
import br.edu.sma.dto.RequisiteResponse;
import br.edu.sma.service.OpeningService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

@RestController
public class OpeningController {
    private final OpeningService openingService;

    public OpeningController(OpeningService openingService) {
        this.openingService = openingService;
    }

    @PostMapping("/openings")
    public ResponseEntity<OpeningDetailResponse> create(@Valid @RequestBody CreateOpeningRequest request) {
        OpeningDetailResponse created = openingService.create(request);
        return ResponseEntity.created(URI.create("/openings/" + created.id())).body(created);
    }

    @GetMapping("/openings")
    public List<OpeningListItem> list() {
        return openingService.list();
    }

    @GetMapping("/openings/{id}")
    public OpeningDetailResponse get(@PathVariable Integer id) {
        return openingService.get(id);
    }

    @PatchMapping("/openings")
    public OpeningDetailResponse patch(@Valid @RequestBody PatchOpeningRequest request) {
        return openingService.patch(request);
    }

    @PostMapping("/openings/{id}/requisites")
    public ResponseEntity<RequisiteResponse> addRequisite(
            @PathVariable Integer id,
            @Valid @RequestBody RequisiteInput request) {
        RequisiteResponse created = openingService.addRequisite(id, request);
        return ResponseEntity.created(URI.create("/openings/" + id + "/requisites/" + created.id())).body(created);
    }

    @DeleteMapping("/openings/{id}/requisites/{requisiteId}")
    public ResponseEntity<Void> deleteRequisite(@PathVariable Integer id, @PathVariable Integer requisiteId) {
        openingService.deleteRequisite(id, requisiteId);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/openings/{id}")
    public ResponseEntity<Void> delete(@PathVariable Integer id) {
        openingService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
