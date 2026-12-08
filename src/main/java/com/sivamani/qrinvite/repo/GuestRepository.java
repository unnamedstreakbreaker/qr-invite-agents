package com.sivamani.qrinvite.repo;

import com.sivamani.qrinvite.domain.Guest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface GuestRepository extends JpaRepository<Guest, Long> {

    Optional<Guest> findByToken(String token);

    List<Guest> findByEventIdOrderByNameAsc(Long eventId);

    List<Guest> findByEventIdAndInvitedAtIsNull(Long eventId);

    List<Guest> findByEventIdAndInvitedAtIsNotNullAndOpenedAtIsNull(Long eventId);

    List<Guest> findTop10ByEventIdAndCheckedInAtIsNotNullOrderByCheckedInAtDesc(Long eventId);

    @Query("select g from Guest g where g.eventId = :eventId and lower(g.name) like lower(concat('%', :q, '%'))")
    List<Guest> searchByName(@Param("eventId") Long eventId, @Param("q") String q);

    /**
     * Atomic "first scan wins": only succeeds if the guest has not been checked in yet.
     * Two gates scanning the same code at the same moment cannot both get a 1.
     */
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
            update Guest g set g.checkedInAt = :now, g.checkedInBy = :by
            where g.token = :token and g.eventId = :eventId
              and g.checkedInAt is null and g.revoked = false""")
    int markCheckedIn(@Param("token") String token, @Param("eventId") Long eventId,
                      @Param("now") Instant now, @Param("by") String by);

    long countByEventId(Long eventId);

    long countByEventIdAndCheckedInAtIsNotNull(Long eventId);

    long countByEventIdAndRsvp(Long eventId, Guest.Rsvp rsvp);

    long countByEventIdAndOpenedAtIsNotNull(Long eventId);
}
