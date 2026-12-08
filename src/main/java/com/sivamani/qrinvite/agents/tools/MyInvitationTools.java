package com.sivamani.qrinvite.agents.tools;

import com.sivamani.qrinvite.domain.Guest;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;

/**
 * Guest-facing tools for the RSVP Concierge. Bound to ONE guest at construction time,
 * so the model cannot read or change anyone else's invitation, whatever the guest types.
 */
public class MyInvitationTools {
    private final AgentDeps deps;
    private final Long guestId;
    private final String actor;

    public MyInvitationTools(AgentDeps deps, Long guestId) {
        this.deps = deps;
        this.guestId = guestId;
        this.actor = "agent:rsvp-concierge(guest:" + guestId + ")";
    }

    public record MyInvitation(String name, String category, String seatingZone, String entryLane, String rsvp, int plusOnesAllowed, int plusOnesConfirmed, boolean checkedIn) {
    }

    @Tool(description = "Get this guest's own invitation: name, category, seating zone, entry lane, RSVP status, how many extra people they may bring")
    public MyInvitation getMyInvitation() {
        Guest g = deps.guests().get(guestId);
        return new MyInvitation(g.name, g.category.label, g.category.zone, g.category.lane, g.rsvp.name(), g.plusOnesAllowed, g.plusOnesConfirmed, g.checkedInAt != null);
    }

    @Tool(description = "Record whether this guest is attending, and how many extra people they are bringing")
    public String updateMyRsvp(
            @ToolParam(description = "true if attending, false if not") boolean attending,
            @ToolParam(description = "Number of extra people coming with them (0 if none)") int plusOnes) {
        try {
            Guest g = deps.guests().updateRsvp(guestId, attending ? Guest.Rsvp.YES : Guest.Rsvp.NO, plusOnes, actor);
            return "Saved: " + g.rsvp + (g.plusOnesConfirmed > 0 ? " with +" + g.plusOnesConfirmed : "");
        } catch (IllegalArgumentException e) {
            return "Not saved: " + e.getMessage() + ". Offer to pass a request to the host instead.";
        }
    }

    @Tool(description = "Pass a note or request to the host, e.g. dietary needs, accessibility, asking for an extra +1, arriving late")
    public String addNoteForHost(@ToolParam(description = "The note, in one short sentence") String note) {
        deps.guests().addNote(guestId, note, actor);
        return "Note passed to the host";
    }
}
