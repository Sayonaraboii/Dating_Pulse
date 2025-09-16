package com.pulse.app.config;



import com.pulse.app.service.ChatService;
import com.pulse.app.service.ProfileService;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;


@Configuration
@EnableScheduling
public class CleanupConfig {
    private final ProfileService profileService;
    private final ChatService chatService;


    public CleanupConfig(ProfileService profileService, ChatService chatService) {
        this.profileService = profileService;
        this.chatService = chatService;
    }


    // каждые 10 минут — очистка просроченных профилей и сообщений
    @Scheduled(fixedDelay = 600_000)
    public void cleanup() {
        profileService.cleanupExpiredProfiles();
        chatService.cleanupExpiredMessages();
    }
}
