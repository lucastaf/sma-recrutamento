package br.edu.sma.notification;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface NotificationRepository extends JpaRepository<Notification, Integer> {
    List<Notification> findAllByCandidateIdOrderBySentAtAsc(Integer candidateId);
}
