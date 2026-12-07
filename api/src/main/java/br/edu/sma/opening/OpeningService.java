package br.edu.sma.opening;

import br.edu.sma.candidate.CandidateRepository;
import br.edu.sma.interview.InterviewRepository;
import br.edu.sma.opening.OpeningDtos.OpeningDetail;
import br.edu.sma.opening.OpeningDtos.OpeningInput;
import br.edu.sma.opening.OpeningDtos.OpeningSummary;
import br.edu.sma.opening.OpeningDtos.RequisiteView;
import br.edu.sma.shared.BusinessTime;
import br.edu.sma.shared.OpeningCount;
import br.edu.sma.shared.error.BusinessRuleException;
import br.edu.sma.shared.error.NotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class OpeningService {
    private final OpeningRepository openings;
    private final CandidateRepository candidates;
    private final InterviewRepository interviews;

    public OpeningService(OpeningRepository openings, CandidateRepository candidates, InterviewRepository interviews) {
        this.openings = openings;
        this.candidates = candidates;
        this.interviews = interviews;
    }

    @Transactional(readOnly = true)
    public List<OpeningSummary> list() {
        Map<Integer, Long> candidateCounts = toMap(candidates.countGroupedByOpening());
        Map<Integer, Long> interviewCounts = toMap(interviews.countGroupedByOpening());
        return openings.findAllByOrderByCreatedAtDesc().stream()
                .map(opening -> new OpeningSummary(
                        opening.getId(), opening.getTitle(), opening.isOpen(), opening.getMinScore(),
                        opening.getMaxInterviews(),
                        candidateCounts.getOrDefault(opening.getId(), 0L),
                        interviewCounts.getOrDefault(opening.getId(), 0L),
                        BusinessTime.toLocal(opening.getCreatedAt())))
                .toList();
    }

    @Transactional(readOnly = true)
    public OpeningDetail get(Integer id) {
        return toDetail(require(id));
    }

    @Transactional
    public OpeningDetail create(OpeningInput input) {
        Opening opening = new Opening(input.title().trim(), input.description().trim(), input.minScore(),
                input.maxInterviews(), input.open());
        opening.replaceRequisites(toRequisites(input));
        return toDetail(openings.save(opening));
    }

    @Transactional
    public OpeningDetail update(Integer id, OpeningInput input) {
        Opening opening = require(id);
        opening.update(input.title().trim(), input.description().trim(), input.minScore(),
                input.maxInterviews(), input.open());
        opening.replaceRequisites(toRequisites(input));
        openings.flush();
        return toDetail(opening);
    }

    @Transactional
    public OpeningDetail setOpen(Integer id, boolean open) {
        Opening opening = require(id);
        opening.setOpen(open);
        return toDetail(opening);
    }

    @Transactional
    public void delete(Integer id) {
        Opening opening = require(id);
        if (candidates.existsByOpeningId(id)) {
            throw new BusinessRuleException(
                    "A vaga já tem candidaturas e não pode ser excluída. Feche a vaga para bloquear novos envios.");
        }
        openings.delete(opening);
    }

    public Opening require(Integer id) {
        return openings.findById(id).orElseThrow(() -> new NotFoundException("Vaga não encontrada: " + id));
    }

    private static List<Requisite> toRequisites(OpeningInput input) {
        return input.requisites().stream()
                .map(requisite -> new Requisite(requisite.text(), requisite.weight()))
                .toList();
    }

    private OpeningDetail toDetail(Opening opening) {
        List<RequisiteView> requisites = opening.getRequisites().stream()
                .map(requisite -> new RequisiteView(requisite.getId(), requisite.getText(), requisite.getWeight()))
                .toList();
        return new OpeningDetail(opening.getId(), opening.getTitle(), opening.getDescription(), opening.isOpen(),
                opening.getMinScore(), opening.getMaxInterviews(),
                candidates.countByOpeningId(opening.getId()), interviews.countByOpeningId(opening.getId()),
                BusinessTime.toLocal(opening.getCreatedAt()), requisites);
    }

    private static Map<Integer, Long> toMap(List<OpeningCount> counts) {
        return counts.stream().collect(Collectors.toMap(OpeningCount::getOpeningId, OpeningCount::getTotal));
    }
}
