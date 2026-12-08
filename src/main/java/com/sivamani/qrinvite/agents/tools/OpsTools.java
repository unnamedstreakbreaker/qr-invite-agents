package com.sivamani.qrinvite.agents.tools;

import com.sivamani.qrinvite.agents.tools.AgentDeps.GuestView;
import com.sivamani.qrinvite.core.StatsService;
import com.sivamani.qrinvite.domain.AuditEntry;
import org.springframework.ai.tool.annotation.Tool;

import java.util.List;

/** Read-only live numbers for the Live Ops Agent. */
public class OpsTools {
    private final AgentDeps deps;
    private final Long eventId;

    public OpsTools(AgentDeps deps, Long eventId) {
        this.deps = deps;
        this.eventId = eventId;
    }

    @Tool(description = "Live counts: invited, opened, RSVP yes/no/pending, checked in, expected and arrived headcount incl. plus-ones")
    public StatsService.Stats getLiveStats() {
        return deps.stats().stats(eventId);
    }

    @Tool(description = "VVIP and VIP guests who have not arrived yet, VVIPs first")
    public List<GuestView> listPendingPriorityGuests() {
        return deps.stats().pendingPriority(eventId).stream().map(GuestView::of).toList();
    }

    @Tool(description = "The 10 most recent arrivals with time and gate")
    public List<GuestView> recentArrivals() {
        return deps.stats().recentArrivals(eventId).stream().map(GuestView::of).toList();
    }

    @Tool(description = "Recent activity log (check-ins, duplicates, invalid scans, RSVPs) to spot problems such as a busy gate or repeated invalid codes")
    public List<String> recentActivity() {
        return deps.audit().recent(eventId).stream()
                .map((AuditEntry a) -> a.at + " " + a.actor + " " + a.action + " " + (a.detail == null ? "" : a.detail))
                .toList();
    }
}
