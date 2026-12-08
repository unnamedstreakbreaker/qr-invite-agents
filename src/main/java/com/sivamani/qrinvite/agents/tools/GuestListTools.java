package com.sivamani.qrinvite.agents.tools;

import com.sivamani.qrinvite.agents.tools.AgentDeps.GuestView;
import com.sivamani.qrinvite.domain.Guest;
import com.sivamani.qrinvite.domain.GuestCategory;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Used by the Guest List Agent to turn messy input into clean guest records. */
public class GuestListTools {
    private final AgentDeps deps;
    private final Long eventId;
    private final String actor;

    public GuestListTools(AgentDeps deps, Long eventId, String actor) {
        this.deps = deps;
        this.eventId = eventId;
        this.actor = actor;
    }

    @Tool(description = "Add one guest to the event. A unique QR token is generated automatically.")
    public GuestView addGuest(
            @ToolParam(description = "Full name, properly capitalised") String name,
            @ToolParam(description = "Mobile number; 10-digit Indian numbers are fine", required = false) String phone,
            @ToolParam(description = "Email address", required = false) String email,
            @ToolParam(description = "Extra people this guest may bring; -1 if not stated (uses the category default)") int plusOnesAllowed,
            @ToolParam(description = "VVIP, VIP, FAMILY or GUEST") String category) {
        return GuestView.of(deps.guests().add(eventId, name, phone, email, plusOnesAllowed,
                GuestCategory.parse(category), actor));
    }

    @Tool(description = "Change an existing guest's category (VVIP, VIP, FAMILY or GUEST)")
    public GuestView setCategory(@ToolParam(description = "Guest id") Long guestId,
                                 @ToolParam(description = "VVIP, VIP, FAMILY or GUEST") String category) {
        deps.guestInEvent(guestId, eventId);
        return GuestView.of(deps.guests().setCategory(guestId, GuestCategory.parse(category), actor));
    }

    @Tool(description = "List every guest already on the event's list")
    public List<GuestView> listGuests() {
        return deps.guests().list(eventId).stream().map(GuestView::of).toList();
    }

    @Tool(description = "Find pairs of guests that look like duplicates (same phone, same email, or very similar names)")
    public List<String> findPossibleDuplicates() {
        List<Guest> all = deps.guests().list(eventId);
        List<String> out = new ArrayList<>();
        for (int i = 0; i < all.size(); i++) {
            for (int j = i + 1; j < all.size(); j++) {
                Guest a = all.get(i), b = all.get(j);
                String reason = null;
                if (a.phone != null && a.phone.equals(b.phone)) reason = "same phone";
                else if (a.email != null && a.email.equals(b.email)) reason = "same email";
                else if (similarNames(a.name, b.name)) reason = "similar names";
                if (reason != null) out.add(a.name + " (#" + a.id + ") vs " + b.name + " (#" + b.id + "): " + reason);
            }
        }
        return out;
    }

    static boolean similarNames(String a, String b) {
        String[] x = a.toLowerCase(Locale.ROOT).split("\\s+");
        String[] y = b.toLowerCase(Locale.ROOT).split("\\s+");
        if (!x[0].equals(y[0])) return false;
        if (x.length == 1 || y.length == 1) return true;
        String lx = x[x.length - 1], ly = y[y.length - 1];
        return lx.startsWith(ly.substring(0, 1)) && (lx.length() <= 2 || ly.length() <= 2 || lx.equals(ly));
    }
}
