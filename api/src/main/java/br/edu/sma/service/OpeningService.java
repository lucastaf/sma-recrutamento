package br.edu.sma.service;

import br.edu.sma.dto.CreateOpeningRequest;
import br.edu.sma.dto.OpeningDetailResponse;
import br.edu.sma.dto.OpeningListItem;
import br.edu.sma.dto.PatchOpeningRequest;
import br.edu.sma.dto.RequisiteInput;
import br.edu.sma.dto.RequisiteResponse;
import br.edu.sma.exception.ResourceNotFoundException;
import br.edu.sma.model.Opening;
import br.edu.sma.model.Requisite;
import br.edu.sma.repository.OpeningRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class OpeningService {
    private final OpeningRepository openingRepository;

    public OpeningService(OpeningRepository openingRepository) {
        this.openingRepository = openingRepository;
    }

    @Transactional
    public OpeningDetailResponse create(CreateOpeningRequest request) {
        Opening opening = new Opening();
        opening.setTitle(request.title());
        opening.setDescription(request.description());
        opening.setMinScore(request.minScore());
        opening.setMaxSchedules(request.maxSchedules());
        opening.setOpen(request.open());
        if (request.requisites() != null) {
            if (!request.requisites().isEmpty()
                    && request.requisites().stream().mapToInt(RequisiteInput::weight).sum() <= 0) {
                throw new IllegalArgumentException("A soma dos pesos dos requisitos deve ser maior que zero.");
            }
            request.requisites().forEach(input -> opening.addRequisite(toEntity(input)));
        }
        return toDetail(openingRepository.save(opening));
    }

    @Transactional(readOnly = true)
    public List<OpeningListItem> list() {
        return openingRepository.findAllByOrderByCreatedAtDesc().stream()
                .map(opening -> new OpeningListItem(
                        opening.getId(), opening.getTitle(), opening.isOpen(), opening.getCreatedAt()))
                .toList();
    }

    @Transactional(readOnly = true)
    public OpeningDetailResponse get(Integer id) {
        return toDetail(findOpening(id));
    }

    @Transactional
    public OpeningDetailResponse patch(PatchOpeningRequest request) {
        if (request.title() == null && request.description() == null && request.open() == null) {
            throw new IllegalArgumentException("Informe ao menos um campo para atualizar.");
        }
        Opening opening = findOpening(request.id());
        if (request.title() != null) opening.setTitle(request.title());
        if (request.description() != null) opening.setDescription(request.description());
        if (request.open() != null) opening.setOpen(request.open());
        return toDetail(opening);
    }

    @Transactional
    public RequisiteResponse addRequisite(Integer openingId, RequisiteInput input) {
        Opening opening = findOpening(openingId);
        Requisite requisite = toEntity(input);
        opening.addRequisite(requisite);
        openingRepository.save(opening);
        openingRepository.flush();
        return new RequisiteResponse(requisite.getId(), requisite.getText(), requisite.getWeight());
    }

    @Transactional
    public void deleteRequisite(Integer openingId, Integer requisiteId) {
        Opening opening = findOpening(openingId);
        boolean removed = opening.getRequisites().removeIf(requisite -> requisite.getId().equals(requisiteId));
        if (!removed) {
            throw new ResourceNotFoundException("Requisito não encontrado para esta vaga: " + requisiteId);
        }
    }

    @Transactional
    public void delete(Integer id) {
        Opening opening = findOpening(id);
        // TODO: incluir candidatos e entrevistas quando esses modelos e regras forem implementados.
        openingRepository.delete(opening);
    }

    private Opening findOpening(Integer id) {
        return openingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vaga não encontrada: " + id));
    }

    private Requisite toEntity(RequisiteInput input) {
        Requisite requisite = new Requisite();
        requisite.setText(input.text());
        requisite.setWeight(input.weight());
        return requisite;
    }

    private OpeningDetailResponse toDetail(Opening opening) {
        List<RequisiteResponse> requisites = opening.getRequisites().stream()
                .map(requisite -> new RequisiteResponse(requisite.getId(), requisite.getText(), requisite.getWeight()))
                .toList();
        return new OpeningDetailResponse(opening.getId(), opening.getTitle(), opening.getDescription(),
                opening.getMaxSchedules(), opening.getMinScore(), opening.isOpen(), opening.getCreatedAt(), requisites);
    }
}
