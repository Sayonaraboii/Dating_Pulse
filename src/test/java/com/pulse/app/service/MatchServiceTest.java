package com.pulse.app.service;


import com.pulse.app.entity.LikeEntity;
import com.pulse.app.entity.MatchEntity;
import com.pulse.app.repo.LikeRepo;
import com.pulse.app.repo.MatchRepo;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class MatchServiceTest {

    @Test
    void like_onMutual_createsMatch() throws Exception {
        LikeRepo likeRepo = mock(LikeRepo.class);     // <-- мок ИНТЕРФЕЙСА репозитория
        MatchRepo matchRepo = mock(MatchRepo.class);  // <-- мок ИНТЕРФЕЙСА репозитория
        MatchService svc = new MatchService(likeRepo, matchRepo);

        when(likeRepo.existsByFromUserIdAndToUserId(1L, 2L)).thenReturn(false);
        when(likeRepo.findByFromUserIdAndToUserId(2L, 1L)).thenReturn(Optional.of(new LikeEntity()));
        when(matchRepo.save(any(MatchEntity.class))).thenAnswer(inv -> {
            MatchEntity m = inv.getArgument(0);
            Field idF = MatchEntity.class.getDeclaredField("id");
            idF.setAccessible(true);
            idF.set(m, 100L);
            return m;
        });

        MatchEntity match = svc.like(1L, 2L);

        assertNotNull(match);
        assertEquals(1L, match.getUserA());
        assertEquals(2L, match.getUserB());
        verify(likeRepo).save(any(LikeEntity.class));
        verify(matchRepo).save(any(MatchEntity.class));
    }

    @Test
    void like_noMutual_returnsNull() {
        LikeRepo likeRepo = mock(LikeRepo.class);
        MatchRepo matchRepo = mock(MatchRepo.class);
        MatchService svc = new MatchService(likeRepo, matchRepo);

        when(likeRepo.existsByFromUserIdAndToUserId(1L, 2L)).thenReturn(true); // лайк уже есть
        when(likeRepo.findByFromUserIdAndToUserId(2L, 1L)).thenReturn(Optional.empty());

        MatchEntity match = svc.like(1L, 2L);

        assertNull(match);
        verify(likeRepo, never()).save(any());
        verifyNoInteractions(matchRepo);
    }
}