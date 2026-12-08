package com.sivamani.qrinvite.domain;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name = "guests", indexes = @Index(name = "ux_guest_token", columnList = "token", unique = true))
public class Guest {
    public enum Rsvp { PENDING, YES, NO }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @Column(nullable = false)
    public Long eventId;

    @Column(nullable = false)
    public String name;
    public String phone;
    public String email;

    /** Random, unguessable token encoded in the QR. Never contains personal data. */
    @JsonIgnore
    @Column(nullable = false, unique = true, length = 64)
    public String token;

    public int plusOnesAllowed;
    public int plusOnesConfirmed;
    @Enumerated(EnumType.STRING)
    @Column(length = 16)
    public GuestCategory category = GuestCategory.GUEST;

    @Enumerated(EnumType.STRING)
    public Rsvp rsvp = Rsvp.PENDING;

    @Column(length = 1000)
    public String note;

    public Instant invitedAt;
    public Instant openedAt;
    public Instant checkedInAt;
    public String checkedInBy;
    public boolean revoked;
}
