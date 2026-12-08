package com.sivamani.qrinvite.repo;

import com.sivamani.qrinvite.domain.AuditEntry;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AuditRepository extends JpaRepository<AuditEntry, Long> {
    List<AuditEntry> findTop50ByEventIdOrderByAtDesc(Long eventId);
}
