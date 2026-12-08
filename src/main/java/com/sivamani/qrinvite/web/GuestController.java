package com.sivamani.qrinvite.web;

import com.sivamani.qrinvite.agents.AgentService;
import com.sivamani.qrinvite.agents.tools.EventInfoTools;
import com.sivamani.qrinvite.core.GuestService;
import com.sivamani.qrinvite.core.QrService;
import com.sivamani.qrinvite.domain.Event;
import com.sivamani.qrinvite.domain.Guest;
import com.sivamani.qrinvite.repo.EventRepository;
import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

/** Public, guest-facing endpoints. The token in the URL is the only credential. */
@Controller
public class GuestController {
    private final GuestService guests;
    private final EventRepository events;
    private final QrService qr;
    private final AgentService agents;

    public GuestController(GuestService guests, EventRepository events, QrService qr, AgentService agents) {
        this.guests = guests;
        this.events = events;
        this.qr = qr;
        this.agents = agents;
    }

    /** What a phone camera opens when the guest scans their QR. */
    @GetMapping("/i/{token}")
    public String invitePage(@PathVariable String token) {
        return "forward:/invite.html";
    }

    public record InviteView(String guestName, String category, String categoryLabel, String zone, String lane,
                             int plusOnesAllowed, int plusOnesConfirmed, String rsvp,
                             boolean checkedIn, EventInfoTools.EventDetails event, String inviteUrl) {
    }

    @GetMapping("/api/invite/{token}")
    @ResponseBody
    public InviteView invite(@PathVariable String token) {
        Guest g = guests.byToken(token);
        if (g.revoked) throw new IllegalStateException("This invitation has been replaced. Please use your latest link.");
        guests.markOpened(g);
        Event e = events.findById(g.eventId).orElseThrow();
        return new InviteView(g.name, g.category.name(), g.category.label, g.category.zone, g.category.lane,
                g.plusOnesAllowed, g.plusOnesConfirmed, g.rsvp.name(), g.checkedInAt != null,
                new EventInfoTools.EventDetails(e.name, e.hostName, e.startsAt == null ? null : e.startsAt.toString(),
                        e.venue, e.mapUrl, e.dressCode, e.description),
                qr.inviteUrl(token));
    }

    @GetMapping(value = "/api/invite/{token}/qr.png", produces = MediaType.IMAGE_PNG_VALUE)
    @ResponseBody
    public ResponseEntity<byte[]> qr(@PathVariable String token) {
        Guest g = guests.byToken(token);
        if (g.revoked) return ResponseEntity.notFound().build();
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(qr.png(token, 360));
    }

    public record RsvpRequest(boolean attending, int plusOnes) {
    }

    @PostMapping("/api/invite/{token}/rsvp")
    @ResponseBody
    public InviteView rsvp(@PathVariable String token, @RequestBody RsvpRequest req) {
        Guest g = guests.byToken(token);
        guests.updateRsvp(g.id, req.attending() ? Guest.Rsvp.YES : Guest.Rsvp.NO, req.plusOnes(), "guest:" + g.id);
        return invite(token);
    }

    public record ChatRequest(String message) {
    }

    @PostMapping("/api/invite/{token}/chat")
    @ResponseBody
    public AgentService.AgentReply chat(@PathVariable String token, @RequestBody ChatRequest req) {
        Guest g = guests.byToken(token);
        if (g.revoked) throw new IllegalStateException("This invitation has been replaced.");
        return agents.runForGuest(g, req.message());
    }
}
