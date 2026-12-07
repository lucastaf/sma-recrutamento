package br.edu.sma.opening;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface OpeningRepository extends JpaRepository<Opening, Integer> {
    List<Opening> findAllByOrderByCreatedAtDesc();

    /** Trava a vaga para serializar a checagem do limite de entrevistas e a criação de uma nova. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select o from Opening o where o.id = :id")
    Optional<Opening> findByIdForUpdate(Integer id);
}
