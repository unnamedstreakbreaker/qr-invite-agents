package com.sivamani.qrinvite.messaging;

import com.sivamani.qrinvite.domain.Guest;
import com.sivamani.qrinvite.domain.OutboxMessage;

/**
 * Delivery channel abstraction. Swap {@link LoggingMessageGateway} for a WhatsApp Business
 * Cloud API or SMTP implementation when going live.
 */
public interface MessageGateway {
    void send(OutboxMessage message, Guest guest, String inviteUrl);
}
