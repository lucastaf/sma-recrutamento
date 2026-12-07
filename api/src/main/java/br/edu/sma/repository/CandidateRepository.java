package br.edu.sma.repository;

import br.edu.sma.model.Candidate;
import br.edu.sma.model.CandidateStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CandidateRepository extends JpaRepository<Candidate, Integer> {
    List<Candidate> findByOpeningIdOrderByAppliedAtDesc(Integer openingId);

    List<Candidate> findByStatusOrderByAppliedAtAsc(CandidateStatus status);

    boolean existsByOpeningId(Integer openingId);
}
