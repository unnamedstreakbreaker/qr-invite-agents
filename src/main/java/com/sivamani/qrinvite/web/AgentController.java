package com.sivamani.qrinvite.web;

import com.sivamani.qrinvite.agents.AgentService;
import com.sivamani.qrinvite.agents.AgentType;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;

/** Host/staff agents (staff key required). The guest-facing concierge lives in GuestController. */
@RestController
@RequestMapping("/api/agents")
public class AgentController {
    private final AgentService agents;

    public AgentController(AgentService agents) {
        this.agents = agents;
    }

    public record AgentInfo(String id, String name, String audience) {
    }

    @GetMapping
    public List<AgentInfo> list() {
        return Arrays.stream(AgentType.values())
                .filter(a -> a.audience != AgentType.Audience.GUEST)
                .map(a -> new AgentInfo(a.name(), a.displayName, a.audience.name()))
                .toList();
    }

    public record AgentRequest(Long eventId, String message) {
    }

    @PostMapping("/{agent}")
    public AgentService.AgentReply run(@PathVariable String agent, @RequestBody AgentRequest req) {
        AgentType type = AgentType.valueOf(agent.toUpperCase().replace('-', '_'));
        return agents.run(type, req.eventId(), req.message());
    }
}
