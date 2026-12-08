package com.sivamani.qrinvite.agents.tools;

import com.sivamani.qrinvite.agents.tools.AgentDeps.GuestView;
import com.sivamani.qrinvite.domain.Guest;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;

import java.util.List;

/**
 * Read-only tools for the Gate Assist Agent. There is intentionally NO check-in tool here:
 * the agent recommends, and gate staff press the button.
 */
public class GateTools {
    private final AgentDeps deps;
    private final Long eventId;

    public GateTools(AgentDeps deps, Long eventId) {
        this.deps = deps;
        this.eventId = eventId;
    }

    @Tool(description = "Search the guest list by (part of) a name")
    public List<GuestView> searchGuests(@ToolParam(description = "Name or part of a name") String name) {
        return deps.guests().search(eventId, name).stream().map(GuestView::of).toList();
    }

    @Tool(description = "Full status of one guest: category, seating zone, RSVP, allowed and confirmed plus-ones, whether and when they checked in, notes")
    public GuestView getGuestStatus(@ToolParam(description = "Guest id") Long guestId) {
        Guest g = deps.guestInEvent(guestId, eventId);
        return GuestView.of(g);
    }
}
