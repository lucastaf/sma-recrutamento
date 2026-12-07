package br.edu.sma.repository;

import br.edu.sma.model.Schedule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface ScheduleRepository extends JpaRepository<Schedule, Integer> {
    long countByOpeningId(Integer openingId);

    Optional<Schedule> findByCandidateId(Integer candidateId);

    List<Schedule> findByCandidateIdIn(Collection<Integer> candidateIds);

    @Query("select s.scheduleTime from Schedule s where s.scheduleTime > :from")
    List<LocalDateTime> findOccupiedTimesAfter(@Param("from") LocalDateTime from);

    @Query("select s from Schedule s join fetch s.candidate join fetch s.opening order by s.scheduleTime")
    List<Schedule> findAllWithDetails();
}
