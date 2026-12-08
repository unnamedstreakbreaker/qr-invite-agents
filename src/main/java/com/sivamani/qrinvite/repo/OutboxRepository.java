package com.sivamani.qrinvite.repo;

import com.sivamani.qrinvite.domain.OutboxMessage;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OutboxRepository extends JpaRepository<OutboxMessage, Long> {
    List<OutboxMessage> findByEventIdAndStatusOrderByCreatedAtAsc(Long eventId, OutboxMessage.Status status);
}
