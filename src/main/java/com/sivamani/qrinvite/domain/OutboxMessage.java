package com.sivamani.qrinvite.domain;

import jakarta.persistence.*;

import java.time.Instant;

/**
 * Every outgoing message drafted by an agent lands here first.
 * Nothing is sent until the host approves it (human-in-the-loop).
 */
@Entity
@Table(name = "outbox")
public class OutboxMessage {
    public enum Status { PENDING_APPROVAL, SENT, REJECTED }
    public enum Channel { WHATSAPP, EMAIL, SMS }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    public Long eventId;
    public Long guestId;
    public String guestName;

    @Enumerated(EnumType.STRING)
    public Channel channel;

    @Column(length = 4000)
    public String body;

    /** INVITATION, REMINDER, THANK_YOU, ... */
    public String kind;

    @Enumerated(EnumType.STRING)
    public Status status = Status.PENDING_APPROVAL;

    public String createdBy;
    public Instant createdAt = Instant.now();
    public Instant decidedAt;
}
