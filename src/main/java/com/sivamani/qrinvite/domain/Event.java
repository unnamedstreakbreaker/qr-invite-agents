package com.sivamani.qrinvite.domain;

import jakarta.persistence.*;

import java.time.LocalDateTime;

/** An event that guests are invited to. Public fields keep the prototype compact. */
@Entity
@Table(name = "events")
public class Event {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @Column(nullable = false)
    public String name;

    public String hostName;
    public LocalDateTime startsAt;
    public String venue;
    public String mapUrl;
    public String dressCode;

    @Column(length = 2000)
    public String description;
}
