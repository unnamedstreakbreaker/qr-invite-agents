package com.sivamani.qrinvite.core;

import com.sivamani.qrinvite.domain.Guest;
import com.sivamani.qrinvite.repo.GuestRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class StatsService {
    private final GuestRepository guests;

    public StatsService(GuestRepository guests) {
        this.guests = guests;
    }

    public record Stats(long invited, long opened, long rsvpYes, long rsvpNo, long rsvpPending,
                        long checkedIn, long expectedHeadcount, long arrivedHeadcount) {
    }

    public Stats stats(Long eventId) {
        List<Guest> all = guests.findByEventIdOrderByNameAsc(eventId);
        long expected = all.stream().filter(g -> g.rsvp != Guest.Rsvp.NO).mapToLong(g -> 1 + g.plusOnesConfirmed).sum();
        long arrived = all.stream().filter(g -> g.checkedInAt != null).mapToLong(g -> 1 + g.plusOnesConfirmed).sum();
        return new Stats(
                all.size(),
                guests.countByEventIdAndOpenedAtIsNotNull(eventId),
                guests.countByEventIdAndRsvp(eventId, Guest.Rsvp.YES),
                guests.countByEventIdAndRsvp(eventId, Guest.Rsvp.NO),
                guests.countByEventIdAndRsvp(eventId, Guest.Rsvp.PENDING),
                guests.countByEventIdAndCheckedInAtIsNotNull(eventId),
                expected, arrived);
    }

    public List<Guest> pendingVips(Long eventId) {
        return guests.findByEventIdOrderByNameAsc(eventId).stream()
                .filter(g -> g.vip && g.checkedInAt == null && g.rsvp != Guest.Rsvp.NO).toList();
    }

    public List<Guest> recentArrivals(Long eventId) {
        return guests.findTop10ByEventIdAndCheckedInAtIsNotNullOrderByCheckedInAtDesc(eventId);
    }
}
