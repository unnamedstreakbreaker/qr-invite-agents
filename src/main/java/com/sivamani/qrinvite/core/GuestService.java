package com.sivamani.qrinvite.core;

import com.sivamani.qrinvite.domain.Guest;
import com.sivamani.qrinvite.domain.GuestCategory;
import com.sivamani.qrinvite.repo.GuestRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

@Service
public class GuestService {
    private final GuestRepository guests;
    private final TokenService tokens;
    private final AuditService audit;

    public GuestService(GuestRepository guests, TokenService tokens, AuditService audit) {
        this.guests = guests;
        this.tokens = tokens;
        this.audit = audit;
    }

    /** plusOnesAllowed &lt; 0 means "use the category's default". */
    @Transactional
    public Guest add(Long eventId, String name, String phone, String email, int plusOnesAllowed,
                     GuestCategory category, String actor) {
        Guest g = new Guest();
        g.eventId = eventId;
        g.name = name.trim();
        g.phone = normalisePhone(phone);
        g.email = email == null || email.isBlank() ? null : email.trim().toLowerCase();
        g.category = category == null ? GuestCategory.GUEST : category;
        g.plusOnesAllowed = plusOnesAllowed < 0 ? g.category.defaultPlusOnes : plusOnesAllowed;
        g.token = tokens.newToken();
        Guest saved = guests.save(g);
        audit.record(eventId, actor, "GUEST_ADDED", saved.name + " (" + saved.category.label + ")");
        return saved;
    }

    @Transactional
    public Guest setCategory(Long guestId, GuestCategory category, String actor) {
        Guest g = get(guestId);
        g.category = category;
        audit.record(g.eventId, actor, "CATEGORY", g.name + " -> " + category.label);
        return guests.save(g);
    }

    /** CSV columns: name,phone,email,plusOnes,category (VVIP/VIP/Family/Guest). Header row optional; blank plusOnes = tier default. */
    @Transactional
    public List<Guest> importCsv(Long eventId, String csv, String actor) {
        List<Guest> added = new ArrayList<>();
        for (String line : csv.split("\\R")) {
            if (line.isBlank() || line.toLowerCase().startsWith("name,")) continue;
            String[] c = line.split(",", -1);
            String name = c[0].trim();
            if (name.isEmpty()) continue;
            String phone = c.length > 1 ? c[1] : null;
            String email = c.length > 2 ? c[2] : null;
            int plus = c.length > 3 && !c[3].isBlank() ? Integer.parseInt(c[3].trim()) : -1;
            GuestCategory cat = GuestCategory.parse(c.length > 4 ? c[4] : null);
            added.add(add(eventId, name, phone, email, plus, cat, actor));
        }
        return added;
    }

    public Guest get(Long guestId) {
        return guests.findById(guestId).orElseThrow(() -> new NoSuchElementException("No guest " + guestId));
    }

    public Guest byToken(String token) {
        return guests.findByToken(token).orElseThrow(() -> new NoSuchElementException("Invalid invitation"));
    }

    public List<Guest> list(Long eventId) {
        return guests.findByEventIdOrderByNameAsc(eventId);
    }

    public List<Guest> search(Long eventId, String q) {
        return guests.searchByName(eventId, q == null ? "" : q.trim());
    }

    @Transactional
    public void markOpened(Guest g) {
        if (g.openedAt == null) {
            g.openedAt = Instant.now();
            guests.save(g);
            audit.record(g.eventId, "guest:" + g.id, "INVITE_OPENED", g.name);
        }
    }

    @Transactional
    public Guest updateRsvp(Long guestId, Guest.Rsvp rsvp, int plusOnes, String actor) {
        Guest g = get(guestId);
        if (plusOnes > g.plusOnesAllowed) {
            throw new IllegalArgumentException("Only " + g.plusOnesAllowed + " extra guest(s) allowed on this invitation");
        }
        g.rsvp = rsvp;
        g.plusOnesConfirmed = rsvp == Guest.Rsvp.YES ? Math.max(0, plusOnes) : 0;
        audit.record(g.eventId, actor, "RSVP", g.name + " -> " + rsvp + " +" + g.plusOnesConfirmed);
        return guests.save(g);
    }

    @Transactional
    public Guest addNote(Long guestId, String note, String actor) {
        Guest g = get(guestId);
        g.note = g.note == null ? note : g.note + " | " + note;
        audit.record(g.eventId, actor, "NOTE", g.name + ": " + note);
        return guests.save(g);
    }

    /** Lost or leaked QR: issue a new token. The old QR immediately becomes INVALID. */
    @Transactional
    public Guest reissue(Long guestId, String actor) {
        Guest g = get(guestId);
        if (g.checkedInAt != null) throw new IllegalStateException(g.name + " is already checked in");
        g.token = tokens.newToken();
        audit.record(g.eventId, actor, "QR_REISSUED", g.name);
        return guests.save(g);
    }

    @Transactional
    public void markInvited(Long guestId) {
        Guest g = get(guestId);
        g.invitedAt = Instant.now();
        guests.save(g);
    }

    static String normalisePhone(String phone) {
        if (phone == null || phone.isBlank()) return null;
        String digits = phone.replaceAll("[^0-9+]", "");
        if (digits.startsWith("+")) return digits;
        if (digits.length() == 10) return "+91" + digits; // default to India
        if (digits.startsWith("0") && digits.length() == 11) return "+91" + digits.substring(1);
        return digits;
    }
}
