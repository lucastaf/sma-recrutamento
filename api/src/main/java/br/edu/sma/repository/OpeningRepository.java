package br.edu.sma.repository;

import br.edu.sma.model.Opening;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OpeningRepository extends JpaRepository<Opening, Integer> {
    List<Opening> findAllByOrderByCreatedAtDesc();
}
