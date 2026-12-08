package com.sivamani.qrinvite.domain;

import jakarta.persistence.*;

import java.time.Instant;

/** Who (person or agent) did what, and when. */
@Entity
@Table(name = "audit_log")
public class AuditEntry {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    public Long eventId;
    public String actor;
    public String action;

    @Column(length = 2000)
    public String detail;

    public Instant at = Instant.now();

    public static AuditEntry of(Long eventId, String actor, String action, String detail) {
        AuditEntry e = new AuditEntry();
        e.eventId = eventId;
        e.actor = actor;
        e.action = action;
        e.detail = detail;
        return e;
    }
}
