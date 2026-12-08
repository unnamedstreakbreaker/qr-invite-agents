package com.sivamani.qrinvite.core;

import com.sivamani.qrinvite.domain.AuditEntry;
import com.sivamani.qrinvite.repo.AuditRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AuditService {
    private final AuditRepository repo;

    public AuditService(AuditRepository repo) {
        this.repo = repo;
    }

    public void record(Long eventId, String actor, String action, String detail) {
        repo.save(AuditEntry.of(eventId, actor, action, detail));
    }

    public List<AuditEntry> recent(Long eventId) {
        return repo.findTop50ByEventIdOrderByAtDesc(eventId);
    }
}
