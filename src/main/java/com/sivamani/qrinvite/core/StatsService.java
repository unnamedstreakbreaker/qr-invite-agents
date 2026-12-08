package com.sivamani.qrinvite.core;

import com.sivamani.qrinvite.domain.Guest;
import com.sivamani.qrinvite.domain.GuestCategory;

import java.util.LinkedHashMap;
import java.util.Map;
import com.sivamani.qrinvite.repo.GuestRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class StatsService {
    private final GuestRepository guests;

    public StatsService(GuestRepository guests) {
        this.guests = guests;
    }

    public record CategoryStats(String label, long guests, long expectedHeadcount, long arrivedHeadcount) {
    }

    public record Stats(long invited, long opened, long rsvpYes, long rsvpNo, long rsvpPending,
                        long checkedIn, long expectedHeadcount, long arrivedHeadcount,
                        Map<GuestCategory, CategoryStats> byCategory) {
    }

    public Stats stats(Long eventId) {
        List<Guest> all = guests.findByEventIdOrderByNameAsc(eventId);
        long expected = all.stream().filter(g -> g.rsvp != Guest.Rsvp.NO).mapToLong(g -> 1 + g.plusOnesConfirmed).sum();
        long arrived = all.stream().filter(g -> g.checkedInAt != null).mapToLong(g -> 1 + g.plusOnesConfirmed).sum();
        Map<GuestCategory, CategoryStats> byCat = new LinkedHashMap<>();
        for (GuestCategory c : GuestCategory.values()) {
            List<Guest> in = all.stream().filter(g -> g.category == c).toList();
            if (in.isEmpty()) continue;
            byCat.put(c, new CategoryStats(c.label, in.size(),
                    in.stream().filter(g -> g.rsvp != Guest.Rsvp.NO).mapToLong(g -> 1 + g.plusOnesConfirmed).sum(),
                    in.stream().filter(g -> g.checkedInAt != null).mapToLong(g -> 1 + g.plusOnesConfirmed).sum()));
        }
        return new Stats(
                all.size(),
                guests.countByEventIdAndOpenedAtIsNotNull(eventId),
                guests.countByEventIdAndRsvp(eventId, Guest.Rsvp.YES),
                guests.countByEventIdAndRsvp(eventId, Guest.Rsvp.NO),
                guests.countByEventIdAndRsvp(eventId, Guest.Rsvp.PENDING),
                guests.countByEventIdAndCheckedInAtIsNotNull(eventId),
                expected, arrived, byCat);
    }

    /** VVIP and VIP guests who have not arrived yet, VVIPs first. */
    public List<Guest> pendingPriority(Long eventId) {
        return guests.findByEventIdOrderByNameAsc(eventId).stream()
                .filter(g -> g.category != null && g.category.priority && g.checkedInAt == null && g.rsvp != Guest.Rsvp.NO)
                .sorted(java.util.Comparator.comparing((Guest g) -> g.category)).toList();
    }

    public List<Guest> recentArrivals(Long eventId) {
        return guests.findTop10ByEventIdAndCheckedInAtIsNotNullOrderByCheckedInAtDesc(eventId);
    }
}
