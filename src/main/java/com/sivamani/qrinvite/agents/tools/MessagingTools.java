package com.sivamani.qrinvite.agents.tools;

import com.sivamani.qrinvite.agents.tools.AgentDeps.GuestView;
import com.sivamani.qrinvite.domain.Guest;
import com.sivamani.qrinvite.domain.OutboxMessage;
import com.sivamani.qrinvite.repo.GuestRepository;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;

import java.util.List;

/**
 * Used by the Invitation, Reminder and Wrap-up agents.
 * Agents can only DRAFT messages; the host approves them before anything is sent.
 */
public class MessagingTools {
    private final AgentDeps deps;
    private final Long eventId;
    private final String actor;

    public MessagingTools(AgentDeps deps, Long eventId, String actor) {
        this.deps = deps;
        this.eventId = eventId;
        this.actor = actor;
    }

    @Tool(description = "Guests in one category (VVIP, VIP, FAMILY or GUEST)")
    public List<GuestView> listGuestsInCategory(@ToolParam(description = "VVIP, VIP, FAMILY or GUEST") String category) {
        com.sivamani.qrinvite.domain.GuestCategory c = com.sivamani.qrinvite.domain.GuestCategory.parse(category);
        return filter(g -> g.category == c);
    }

    @Tool(description = "Guests who have not been sent an invitation yet")
    public List<GuestView> listUninvitedGuests() {
        return filter(g -> g.invitedAt == null && !g.revoked);
    }

    @Tool(description = "Guests who were sent an invitation but have not opened it yet")
    public List<GuestView> listInvitedButNotOpened() {
        return filter(g -> g.invitedAt != null && g.openedAt == null);
    }

    @Tool(description = "Guests whose RSVP is still pending")
    public List<GuestView> listRsvpPending() {
        return filter(g -> g.rsvp == Guest.Rsvp.PENDING && !g.revoked);
    }

    @Tool(description = "Guests who attended (checked in at the gate)")
    public List<GuestView> listAttended() {
        return filter(g -> g.checkedInAt != null);
    }

    @Tool(description = "Guests who said yes or did not reply but never arrived")
    public List<GuestView> listNoShows() {
        return filter(g -> g.checkedInAt == null && g.rsvp != Guest.Rsvp.NO && g.invitedAt != null);
    }

    @Tool(description = """
            Draft a personalised message for ONE guest. It is queued for the host's approval and is NOT sent yet.
            The guest's personal invitation link with their QR is attached automatically, so do not invent links.""")
    public String draftMessage(
            @ToolParam(description = "Guest id") Long guestId,
            @ToolParam(description = "WHATSAPP, EMAIL or SMS. Prefer WHATSAPP when the guest has a phone") String channel,
            @ToolParam(description = "INVITATION, REMINDER, THANK_YOU or MISSED_YOU") String kind,
            @ToolParam(description = "The message text, personalised for this guest") String body) {
        Guest g = deps.guestInEvent(guestId, eventId);
        OutboxMessage.Channel ch = OutboxMessage.Channel.valueOf(channel.toUpperCase());
        if (ch == OutboxMessage.Channel.EMAIL && g.email == null) return "Cannot draft: " + g.name + " has no email";
        if (ch != OutboxMessage.Channel.EMAIL && g.phone == null) return "Cannot draft: " + g.name + " has no phone";
        OutboxMessage m = deps.outbox().draft(g.id, ch, kind.toUpperCase(), body, actor);
        return "Draft #" + m.id + " queued for host approval (" + ch + " to " + g.name + ")";
    }

    private List<GuestView> filter(java.util.function.Predicate<Guest> p) {
        return deps.guests().list(eventId).stream().filter(p).map(GuestView::of).toList();
    }
}
