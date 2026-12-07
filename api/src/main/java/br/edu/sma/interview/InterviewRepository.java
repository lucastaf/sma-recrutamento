package br.edu.sma.interview;

import br.edu.sma.shared.OpeningCount;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.Set;

public interface InterviewRepository extends JpaRepository<Interview, Integer> {
    long countByOpeningId(Integer openingId);

    Optional<Interview> findByCandidateId(Integer candidateId);

    List<Interview> findAllByOpeningId(Integer openingId);

    @Query("select i from Interview i join fetch i.candidate join fetch i.opening order by i.scheduledAt")
    List<Interview> findAllForAgenda();

    @Query("select i.scheduledAt from Interview i where i.scheduledAt > :after")
    Set<Instant> findBookedSlotsAfter(Instant after);

    @Query("select i.opening.id as openingId, count(i) as total from Interview i group by i.opening.id")
    List<OpeningCount> countGroupedByOpening();
}
