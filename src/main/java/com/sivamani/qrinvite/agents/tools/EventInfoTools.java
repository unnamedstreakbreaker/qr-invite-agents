package com.sivamani.qrinvite.agents.tools;

import com.sivamani.qrinvite.domain.Event;
import org.springframework.ai.tool.annotation.Tool;

/** Read-only event details. Safe for every agent, including guest-facing ones. */
public class EventInfoTools {
    private final AgentDeps deps;
    private final Long eventId;

    public EventInfoTools(AgentDeps deps, Long eventId) {
        this.deps = deps;
        this.eventId = eventId;
    }

    public record EventDetails(String name, String host, String startsAt, String venue, String mapUrl,
                               String dressCode, String description) {
    }

    @Tool(description = "Get the event's name, host, date and time, venue, map link, dress code and description")
    public EventDetails getEventDetails() {
        Event e = deps.events().findById(eventId).orElseThrow();
        return new EventDetails(e.name, e.hostName, e.startsAt == null ? null : e.startsAt.toString(),
                e.venue, e.mapUrl, e.dressCode, e.description);
    }
}
