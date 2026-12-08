package com.sivamani.qrinvite.messaging;

import com.sivamani.qrinvite.domain.Guest;
import com.sivamani.qrinvite.domain.OutboxMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/** Prototype gateway: logs the message instead of sending it. */
@Component
public class LoggingMessageGateway implements MessageGateway {
    private static final Logger log = LoggerFactory.getLogger(LoggingMessageGateway.class);

    @Override
    public void send(OutboxMessage m, Guest g, String inviteUrl) {
        String to = m.channel == OutboxMessage.Channel.EMAIL ? g.email : g.phone;
        log.info("[{}] to {} <{}>:\n{}\nInvite link: {}", m.channel, g.name, to, m.body, inviteUrl);
    }
}
