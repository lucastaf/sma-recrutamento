package br.edu.sma.service;

import java.time.Clock;
import java.util.Arrays;
import java.util.List;

import org.springframework.stereotype.Service;

import br.edu.sma.domain.Vacancy;
import br.edu.sma.persistence.VacancyRepository;
import br.edu.sma.service.exception.InvalidInputException;
import br.edu.sma.service.exception.NotFoundException;

@Service
public class VacancyService {
    private final VacancyRepository vacancies;
    private final Clock clock;

    public VacancyService(VacancyRepository vacancies, Clock clock) {
        this.vacancies = vacancies;
        this.clock = clock;
    }

    public Vacancy criar(String titulo, String descricao, String requisitosTexto) {
        List<String> requisitos = Arrays.stream(requisitosTexto.split("\\R"))
            .map(String::trim)
            .map(r -> r.replaceFirst("^[-•*]\\s*", ""))
            .filter(r -> !r.isEmpty())
            .toList();
        if (requisitos.isEmpty()) {
            throw new InvalidInputException("Informe pelo menos um requisito (um por linha).");
        }
        return vacancies.insert(titulo.trim(), descricao == null ? "" : descricao.trim(), requisitos, clock.instant());
    }

    public List<Vacancy> listar() {
        return vacancies.findAll();
    }

    public Vacancy buscar(long id) {
        return vacancies.findById(id).orElseThrow(() -> new NotFoundException("Vaga " + id + " não encontrada."));
    }
}
