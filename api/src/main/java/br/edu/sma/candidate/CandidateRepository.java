package br.edu.sma.candidate;

import br.edu.sma.shared.OpeningCount;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface CandidateRepository extends JpaRepository<Candidate, Integer> {
    List<Candidate> findAllByOpeningIdOrderByAppliedAtDesc(Integer openingId);

    long countByOpeningId(Integer openingId);

    boolean existsByOpeningId(Integer openingId);

    @Query("select c.opening.id as openingId, count(c) as total from Candidate c group by c.opening.id")
    List<OpeningCount> countGroupedByOpening();
}
