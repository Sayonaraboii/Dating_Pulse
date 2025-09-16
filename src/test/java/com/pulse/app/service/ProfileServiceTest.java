package com.pulse.app.service;



import com.pulse.app.dto.ProfileDtos;
import com.pulse.app.entity.EphemeralProfile;
import com.pulse.app.repo.EphemeralProfileRepo;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;

import java.io.File;
import java.nio.file.Files;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

public class ProfileServiceTest {

    private File tmpDir;

    @AfterEach
    void cleanup() throws Exception {
        if (tmpDir != null && tmpDir.exists()) {
            Files.walk(tmpDir.toPath())
                    .map(java.nio.file.Path::toFile)
                    .sorted((a, b) -> -a.compareTo(b))
                    .forEach(File::delete);
        }
    }

    @Test
    void upsert_savesProfile_setsPhotoPath_andTTL() throws Exception {
        EphemeralProfileRepo repo = mock(EphemeralProfileRepo.class); // <-- Мокаем боевой репозиторий
        tmpDir = Files.createTempDirectory("uploads-test").toFile();

        ProfileService svc = new ProfileService(
                repo,
                tmpDir.getAbsolutePath(),
                24
        );

        when(repo.findById(1L)).thenReturn(Optional.empty());
        when(repo.save(any(EphemeralProfile.class))).thenAnswer(inv -> inv.getArgument(0));

        ProfileDtos.UpsertProfile dto = new ProfileDtos.UpsertProfile(
                "Alice", "Bio", 55.75, 37.61, 25, "female", "male"
        );
        MockMultipartFile photo = new MockMultipartFile("photo", "a.jpg", "image/jpeg", new byte[]{1, 2, 3});

        EphemeralProfile p = svc.upsert(1L, dto, photo);

        assertEquals("Alice", p.getDisplayName());
        assertNotNull(p.getExpiresAt());
        assertNotNull(p.getPhotoPath());
        assertTrue(p.getPhotoPath().startsWith("/uploads/"));

        verify(repo).save(any(EphemeralProfile.class)); // <-- save есть у EphemeralProfileRepo
    }

    @Test
    void cleanupExpired_deletesOnlyExpired() {
        EphemeralProfileRepo repo = mock(EphemeralProfileRepo.class);
        ProfileService svc = new ProfileService(
                repo,
                (tmpDir = new File("build/test-uploads")).getPath(),
                24
        );

        EphemeralProfile expired = new EphemeralProfile();
        expired.setUserId(10L);
        expired.setExpiresAt(java.time.Instant.now().minusSeconds(1));

        EphemeralProfile active = new EphemeralProfile();
        active.setUserId(11L);
        active.setExpiresAt(java.time.Instant.now().plusSeconds(3600));

        when(repo.findAll()).thenReturn(java.util.List.of(expired, active)); // <-- findAll есть у JpaRepository

        svc.cleanupExpiredProfiles();

        verify(repo).deleteById(10L);
        verify(repo, never()).deleteById(11L);
    }
}