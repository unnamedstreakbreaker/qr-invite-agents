package com.sivamani.qrinvite.domain;

/**
 * Guest tiers. Each tier gets its own invitation design, seating zone, entry lane and
 * default plus-ones, and the gate screen shows the tier in its colour.
 * Add or rename tiers here; the pages read label, zone and lane from the API.
 */
public enum GuestCategory {
    VVIP("VVIP", "Private lounge · Table 1", "VVIP lane, Gate 1", 2, true),
    VIP("VIP", "Front rows · Zone A", "Priority lane", 1, true),
    FAMILY("Family", "Family tables · Zone B", "Main entrance", 2, false),
    GUEST("Guest", "General seating", "Main entrance", 0, false);

    public final String label;
    public final String zone;
    public final String lane;
    public final int defaultPlusOnes;
    /** Host is alerted when a priority guest is still missing. */
    public final boolean priority;

    GuestCategory(String label, String zone, String lane, int defaultPlusOnes, boolean priority) {
        this.label = label;
        this.zone = zone;
        this.lane = lane;
        this.defaultPlusOnes = defaultPlusOnes;
        this.priority = priority;
    }

    /** Lenient parsing for CSV and agent input: "vvip", "V.I.P", "family", "true" (old VIP flag). */
    public static GuestCategory parse(String s) {
        if (s == null || s.isBlank()) return GUEST;
        String k = s.trim().toUpperCase().replaceAll("[^A-Z]", "");
        return switch (k) {
            case "VVIP" -> VVIP;
            case "VIP", "TRUE" -> VIP;
            case "FAMILY", "RELATIVE", "RELATIVES" -> FAMILY;
            default -> GUEST;
        };
    }
}
