package com.sivamani.qrinvite.messaging;

import com.sivamani.qrinvite.core.AuditService;
import com.sivamani.qrinvite.core.GuestService;
import com.sivamani.qrinvite.core.QrService;
import com.sivamani.qrinvite.domain.Guest;
import com.sivamani.qrinvite.domain.OutboxMessage;
import com.sivamani.qrinvite.repo.OutboxRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.NoSuchElementException;

/** Agents draft; the host approves; only then does the gateway send. */
@Service
public class OutboxService {
    private final OutboxRepository outbox;
    private final GuestService guests;
    private final MessageGateway gateway;
    private final QrService qr;
    private final AuditService audit;

    public OutboxService(OutboxRepository outbox, GuestService guests, MessageGateway gateway,
                         QrService qr, AuditService audit) {
        this.outbox = outbox;
        this.guests = guests;
        this.gateway = gateway;
        this.qr = qr;
        this.audit = audit;
    }

    @Transactional
    public OutboxMessage draft(Long guestId, OutboxMessage.Channel channel, String kind, String body, String actor) {
        Guest g = guests.get(guestId);
        OutboxMessage m = new OutboxMessage();
        m.eventId = g.eventId;
        m.guestId = g.id;
        m.guestName = g.name;
        m.channel = channel;
        m.kind = kind;
        m.body = body;
        m.createdBy = actor;
        audit.record(g.eventId, actor, "DRAFTED_" + kind, g.name);
        return outbox.save(m);
    }

    public List<OutboxMessage> pending(Long eventId) {
        return outbox.findByEventIdAndStatusOrderByCreatedAtAsc(eventId, OutboxMessage.Status.PENDING_APPROVAL);
    }

    @Transactional
    public OutboxMessage approve(Long id, String approver) {
        OutboxMessage m = outbox.findById(id).orElseThrow(() -> new NoSuchElementException("No message " + id));
        if (m.status != OutboxMessage.Status.PENDING_APPROVAL) return m;
        Guest g = guests.get(m.guestId);
        gateway.send(m, g, qr.inviteUrl(g.token));
        m.status = OutboxMessage.Status.SENT;
        m.decidedAt = Instant.now();
        if ("INVITATION".equals(m.kind)) guests.markInvited(g.id);
        audit.record(m.eventId, approver, "SENT_" + m.kind, g.name);
        return outbox.save(m);
    }

    @Transactional
    public OutboxMessage reject(Long id, String approver) {
        OutboxMessage m = outbox.findById(id).orElseThrow(() -> new NoSuchElementException("No message " + id));
        m.status = OutboxMessage.Status.REJECTED;
        m.decidedAt = Instant.now();
        audit.record(m.eventId, approver, "REJECTED_" + m.kind, m.guestName);
        return outbox.save(m);
    }
}
