package com.sivamani.qrinvite.core;

import com.sivamani.qrinvite.domain.Guest;
import com.sivamani.qrinvite.domain.GuestCategory;
import com.sivamani.qrinvite.repo.GuestRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Optional;

/**
 * The gate decision. Deliberately plain code, no LLM: fast, deterministic, atomic.
 * Agents may read check-in state, but only a staff action calls {@link #checkIn}.
 */
@Service
public class CheckInService {

    public enum Outcome { VALID, ALREADY_USED, INVALID, REVOKED, WRONG_EVENT }

    /** category, zone and lane tell gate staff where to send the guest. */
    public record Result(Outcome outcome, String guestName, int plusOnes, GuestCategory category,
                         String categoryLabel, String zone, String lane,
                         Instant checkedInAt, String checkedInBy, String message) {
        static Result invalid(String message) {
            return new Result(Outcome.INVALID, null, 0, null, null, null, null, null, null, message);
        }

        static Result of(Outcome o, Guest g, int plusOnes, Instant at, String by, String message) {
            GuestCategory c = g.category == null ? GuestCategory.GUEST : g.category;
            return new Result(o, g.name, plusOnes, c, c.label, c.zone, c.lane, at, by, message);
        }
    }

    private final GuestRepository guests;
    private final AuditService audit;

    public CheckInService(GuestRepository guests, AuditService audit) {
        this.guests = guests;
        this.audit = audit;
    }

    @Transactional
    public Result checkIn(Long eventId, String scanned, String gate) {
        String token = TokenService.extractToken(scanned);
        if (token.isBlank()) return Result.invalid("Empty code");

        Optional<Guest> found = guests.findByToken(token);
        if (found.isEmpty()) {
            audit.record(eventId, gate, "CHECKIN_INVALID", "Unknown code");
            return Result.invalid("Not a valid invitation");
        }
        Guest g = found.get();
        if (!g.eventId.equals(eventId)) {
            return Result.of(Outcome.WRONG_EVENT, g, 0, null, null, "Invitation is for a different event");
        }
        if (g.revoked) {
            audit.record(eventId, gate, "CHECKIN_REVOKED", g.name);
            return Result.of(Outcome.REVOKED, g, 0, null, null, "This code was replaced or cancelled");
        }

        Instant now = Instant.now();
        int updated = guests.markCheckedIn(token, eventId, now, gate);
        if (updated == 1) {
            audit.record(eventId, gate, "CHECKIN_OK", g.name);
            return Result.of(Outcome.VALID, g, g.plusOnesConfirmed, now, gate,
                    "Welcome " + g.name + (g.plusOnesConfirmed > 0 ? " (+" + g.plusOnesConfirmed + ")" : ""));
        }
        Guest current = guests.findByToken(token).orElse(g);
        audit.record(eventId, gate, "CHECKIN_DUPLICATE", g.name);
        return Result.of(Outcome.ALREADY_USED, current, current.plusOnesConfirmed,
                current.checkedInAt, current.checkedInBy, "Already checked in");
    }
}
