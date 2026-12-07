package br.edu.sma.repository;

import br.edu.sma.model.Analysis;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;

public interface AnalysisRepository extends JpaRepository<Analysis, Integer> {
    List<Analysis> findByCandidateIdIn(Collection<Integer> candidateIds);
}
