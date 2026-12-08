package com.sivamani.qrinvite.agents;

import com.sivamani.qrinvite.agents.tools.*;
import com.sivamani.qrinvite.domain.Guest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

/**
 * Runs an agent: system prompt + the tool objects for that agent, scoped to one event (or one guest).
 * Each agent only receives the tools it needs, which is the main guardrail.
 */
@Service
public class AgentService {
    private static final Logger log = LoggerFactory.getLogger(AgentService.class);

    private final ChatClient chat;
    private final AgentDeps deps;
    private final boolean configured;

    public AgentService(ChatClient.Builder builder, AgentDeps deps,
                        @Value("${spring.ai.anthropic.api-key:not-set}") String apiKey) {
        this.chat = builder.build();
        this.deps = deps;
        this.configured = apiKey != null && !apiKey.isBlank() && !"not-set".equals(apiKey);
    }

    public record AgentReply(String agent, String reply) {
    }

    /** Host- or staff-facing agents. */
    public AgentReply run(AgentType type, Long eventId, String message) {
        if (type.audience == AgentType.Audience.GUEST) {
            throw new IllegalArgumentException("Use the guest chat endpoint for " + type.displayName);
        }
        Object[] tools = toolsFor(type, eventId);
        deps.audit().record(eventId, type.actor(), "AGENT_RUN", truncate(message));
        return new AgentReply(type.displayName, call(type, tools, message, ""));
    }

    /** The RSVP Concierge, bound to the guest behind the token. */
    public AgentReply runForGuest(Guest guest, String message) {
        Object[] tools = {new EventInfoTools(deps, guest.eventId), new MyInvitationTools(deps, guest.id)};
        String context = "\nYou are speaking with " + guest.name + ".";
        return new AgentReply(AgentType.RSVP_CONCIERGE.displayName,
                call(AgentType.RSVP_CONCIERGE, tools, message, context));
    }

    private Object[] toolsFor(AgentType type, Long eventId) {
        EventInfoTools event = new EventInfoTools(deps, eventId);
        return switch (type) {
            case GUEST_LIST -> new Object[]{new GuestListTools(deps, eventId, type.actor())};
            case INVITATION, REMINDER, WRAP_UP -> new Object[]{event, new MessagingTools(deps, eventId, type.actor())};
            case GATE_ASSIST -> new Object[]{event, new GateTools(deps, eventId)};
            case LIVE_OPS -> new Object[]{event, new OpsTools(deps, eventId)};
            case RSVP_CONCIERGE -> throw new IllegalArgumentException("guest-scoped");
        };
    }

    private String call(AgentType type, Object[] tools, String message, String extraContext) {
        if (!configured) {
            return "Agents are not configured yet. Set the ANTHROPIC_API_KEY environment variable and restart.";
        }
        try {
            String system = type.systemPrompt + "\nToday is " + LocalDate.now() + "." + extraContext;
            return chat.prompt()
                    .system(system)
                    .user(message)
                    .tools(tools)
                    .call()
                    .content();
        } catch (Exception e) {
            log.error("Agent {} failed", type, e);
            return "Sorry, the " + type.displayName + " hit an error: " + e.getMessage();
        }
    }

    private static String truncate(String s) {
        return s == null ? "" : s.length() > 300 ? s.substring(0, 300) + "..." : s;
    }
}
