package br.edu.sma.repository;

import br.edu.sma.model.Notification;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NotificationRepository extends JpaRepository<Notification, Integer> {
    boolean existsByCandidateId(Integer candidateId);
}
