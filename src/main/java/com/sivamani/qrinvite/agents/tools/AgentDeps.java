package com.sivamani.qrinvite.agents.tools;

import com.sivamani.qrinvite.core.AuditService;
import com.sivamani.qrinvite.core.GuestService;
import com.sivamani.qrinvite.core.QrService;
import com.sivamani.qrinvite.core.StatsService;
import com.sivamani.qrinvite.domain.Guest;
import com.sivamani.qrinvite.messaging.OutboxService;
import com.sivamani.qrinvite.repo.EventRepository;
import org.springframework.stereotype.Component;

/** Services the tool classes are allowed to use. Tool objects are created per request with a fixed scope. */
@Component
public record AgentDeps(GuestService guests, OutboxService outbox, StatsService stats,
                        EventRepository events, QrService qr, AuditService audit) {

    /** Compact, non-sensitive view of a guest that agents see (no token, no QR). */
    public record GuestView(Long id, String name, String phone, String email, int plusOnesAllowed,
                            int plusOnesConfirmed, String category, String zone, String rsvp, boolean invited, boolean opened,
                            String checkedInAt, String checkedInBy, boolean revoked, String note) {
        public static GuestView of(Guest g) {
            return new GuestView(g.id, g.name, g.phone, g.email, g.plusOnesAllowed, g.plusOnesConfirmed, g.category.label, g.category.zone,
                    g.rsvp.name(), g.invitedAt != null, g.openedAt != null,
                    g.checkedInAt == null ? null : g.checkedInAt.toString(), g.checkedInBy, g.revoked, g.note);
        }
    }

    /** Loads a guest and makes sure it belongs to the event the agent is scoped to. */
    public Guest guestInEvent(Long guestId, Long eventId) {
        Guest g = guests.get(guestId);
        if (!g.eventId.equals(eventId)) throw new IllegalArgumentException("Guest " + guestId + " is not part of this event");
        return g;
    }
}
