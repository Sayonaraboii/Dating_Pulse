package com.pulse.app.config;

import org.junit.jupiter.api.Test;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;

import static org.mockito.Mockito.*;

class WebSocketConfigTest {

    @Test
    void configureMessageBroker_setsPrefixesAndBroker() {
        WebSocketConfig cfg = new WebSocketConfig();
        MessageBrokerRegistry reg = mock(MessageBrokerRegistry.class);

        cfg.configureMessageBroker(reg);

        verify(reg).enableSimpleBroker("/topic");
        verify(reg).setApplicationDestinationPrefixes("/app");
        verifyNoMoreInteractions(reg);
    }
}