package com.sivamani.qrinvite.web;

import com.sivamani.qrinvite.core.AuditService;
import com.sivamani.qrinvite.core.GuestService;
import com.sivamani.qrinvite.core.QrService;
import com.sivamani.qrinvite.core.StatsService;
import com.sivamani.qrinvite.domain.AuditEntry;
import com.sivamani.qrinvite.domain.Event;
import com.sivamani.qrinvite.domain.Guest;
import com.sivamani.qrinvite.domain.GuestCategory;
import com.sivamani.qrinvite.domain.OutboxMessage;
import com.sivamani.qrinvite.messaging.OutboxService;
import com.sivamani.qrinvite.repo.EventRepository;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** Host dashboard APIs (staff key required). */
@RestController
@RequestMapping("/api/host")
public class HostController {
    private static final String HOST = "host";

    private final EventRepository events;
    private final GuestService guests;
    private final StatsService stats;
    private final OutboxService outbox;
    private final AuditService audit;
    private final QrService qr;

    public HostController(EventRepository events, GuestService guests, StatsService stats,
                          OutboxService outbox, AuditService audit, QrService qr) {
        this.events = events;
        this.guests = guests;
        this.stats = stats;
        this.outbox = outbox;
        this.audit = audit;
        this.qr = qr;
    }

    @GetMapping("/events")
    public List<Event> events() {
        return events.findAll();
    }

    @PostMapping("/events")
    public Event createEvent(@RequestBody Event e) {
        e.id = null;
        return events.save(e);
    }

    /** Guests with their invite link, so the host can test or share manually. */
    public record GuestRow(Guest guest, String inviteUrl) {
    }

    @GetMapping("/events/{eventId}/guests")
    public List<GuestRow> guests(@PathVariable Long eventId) {
        return guests.list(eventId).stream().map(g -> new GuestRow(g, qr.inviteUrl(g.token))).toList();
    }

    @PostMapping(value = "/events/{eventId}/guests/import", consumes = MediaType.TEXT_PLAIN_VALUE)
    public List<Guest> importCsv(@PathVariable Long eventId, @RequestBody String csv) {
        return guests.importCsv(eventId, csv, HOST);
    }

    @PostMapping("/guests/{guestId}/reissue")
    public GuestRow reissue(@PathVariable Long guestId) {
        Guest g = guests.reissue(guestId, HOST);
        return new GuestRow(g, qr.inviteUrl(g.token));
    }

    public record CategoryRequest(String category) {
    }

    @PostMapping("/guests/{guestId}/category")
    public GuestRow setCategory(@PathVariable Long guestId, @RequestBody CategoryRequest req) {
        Guest g = guests.setCategory(guestId, GuestCategory.parse(req.category()), HOST);
        return new GuestRow(g, qr.inviteUrl(g.token));
    }

    /** Tier definitions (label, zone, lane, default plus-ones) for the dashboard. */
    public record CategoryInfo(String id, String label, String zone, String lane, int defaultPlusOnes) {
    }

    @GetMapping("/categories")
    public List<CategoryInfo> categories() {
        return java.util.Arrays.stream(GuestCategory.values())
                .map(c -> new CategoryInfo(c.name(), c.label, c.zone, c.lane, c.defaultPlusOnes)).toList();
    }

    @GetMapping("/events/{eventId}/stats")
    public StatsService.Stats stats(@PathVariable Long eventId) {
        return stats.stats(eventId);
    }

    @GetMapping("/events/{eventId}/outbox")
    public List<OutboxMessage> pending(@PathVariable Long eventId) {
        return outbox.pending(eventId);
    }

    @PostMapping("/outbox/{id}/approve")
    public OutboxMessage approve(@PathVariable Long id) {
        return outbox.approve(id, HOST);
    }

    @PostMapping("/outbox/{id}/reject")
    public OutboxMessage reject(@PathVariable Long id) {
        return outbox.reject(id, HOST);
    }

    @GetMapping("/events/{eventId}/audit")
    public List<AuditEntry> audit(@PathVariable Long eventId) {
        return audit.recent(eventId);
    }
}
