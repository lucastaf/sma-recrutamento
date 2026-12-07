package br.edu.sma.web;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import br.edu.sma.service.VacancyService;
import br.edu.sma.web.dto.NovaVagaRequest;
import br.edu.sma.web.dto.VagaDto;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/vagas")
public class VagaController {
    private final VacancyService vacancyService;

    public VagaController(VacancyService vacancyService) {
        this.vacancyService = vacancyService;
    }

    @GetMapping
    public List<VagaDto> listar() {
        return vacancyService.listar().stream().map(VagaDto::of).toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public VagaDto criar(@Valid @RequestBody NovaVagaRequest request) {
        return VagaDto.of(vacancyService.criar(request.titulo(), request.descricao(), request.requisitos()));
    }
}
