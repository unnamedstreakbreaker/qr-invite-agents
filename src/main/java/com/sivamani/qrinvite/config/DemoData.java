package com.sivamani.qrinvite.config;

import com.sivamani.qrinvite.core.GuestService;
import com.sivamani.qrinvite.domain.Event;
import com.sivamani.qrinvite.domain.GuestCategory;
import com.sivamani.qrinvite.repo.EventRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalTime;

/** Seeds one demo event with a few guests on first start (disable with SEED_DEMO=false). */
@Component
public class DemoData implements CommandLineRunner {
    private static final Logger log = LoggerFactory.getLogger(DemoData.class);

    private final AppProperties props;
    private final EventRepository events;
    private final GuestService guests;

    public DemoData(AppProperties props, EventRepository events, GuestService guests) {
        this.props = props;
        this.events = events;
        this.guests = guests;
    }

    @Override
    public void run(String... args) {
        if (!props.seedDemo() || events.count() > 0) return;
        Event e = new Event();
        e.name = "Topaz COE Year-End Celebration";
        e.hostName = "Sivamani";
        e.startsAt = LocalDate.now().plusDays(10).atTime(LocalTime.of(18, 30));
        e.venue = "The Park, Beach Road, Visakhapatnam";
        e.mapUrl = "https://maps.google.com/?q=The+Park+Visakhapatnam";
        e.dressCode = "Smart casual";
        e.description = "Dinner, music and awards to close out the year. Parking available at the venue.";
        events.save(e);

        String actor = "seed";
        guests.add(e.id, "Dr. Anil Reddy", "9876500002", null, -1, GuestCategory.VVIP, actor);
        guests.add(e.id, "Lakshmi Devi", "9876500005", "lakshmi@example.com", -1, GuestCategory.VIP, actor);
        guests.add(e.id, "Meena Iyer", "9876500003", "meena@example.com", -1, GuestCategory.FAMILY, actor);
        guests.add(e.id, "Ravi Kumar", "9876543210", "ravi@example.com", 1, GuestCategory.GUEST, actor);
        guests.add(e.id, "Priya Sharma", "9876500001", "priya@example.com", 1, GuestCategory.GUEST, actor);
        guests.add(e.id, "Kiran Rao", null, "kiran@example.com", -1, GuestCategory.GUEST, actor);
        log.info("Seeded demo event #{} with 6 guests across VVIP, VIP, Family and Guest. Open /host.html (staff key: STAFF_KEY env var)", e.id);
    }
}
