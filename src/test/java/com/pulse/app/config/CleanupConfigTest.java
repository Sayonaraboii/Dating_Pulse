package com.pulse.app.config;


import com.pulse.app.service.ChatService;
import com.pulse.app.service.ProfileService;

import org.junit.jupiter.api.Test;

import static org.mockito.Mockito.*;

class CleanupConfigTest {

    @Test
    void cleanup_invokesServices() {
        ProfileService profile = mock(ProfileService.class);
        ChatService chat = mock(ChatService.class);
        CleanupConfig cfg = new CleanupConfig(profile, chat);

        cfg.cleanup();

        verify(profile, times(1)).cleanupExpiredProfiles();
        verify(chat, times(1)).cleanupExpiredMessages();
        verifyNoMoreInteractions(profile, chat);
    }
}