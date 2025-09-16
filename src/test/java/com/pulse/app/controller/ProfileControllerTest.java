package com.pulse.app.controller;



import com.pulse.app.config.SecurityConfig;
import com.pulse.app.dto.ProfileDtos;
import com.pulse.app.entity.EphemeralProfile;
import com.pulse.app.service.ProfileService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.Optional;

import static org.hamcrest.Matchers.is;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = ProfileController.class)
@Import(SecurityConfig.class)
class ProfileControllerTest {

    @Autowired MockMvc mvc;

    @MockBean
    ProfileService profileService;

    @Test
    void upsert_withPhoto_ok() throws Exception {
        EphemeralProfile saved = new EphemeralProfile();
        saved.setUserId(1L);
        saved.setDisplayName("Alice");
        saved.setPhotoPath("/uploads/x.jpg");
        saved.setExpiresAt(Instant.now().plusSeconds(3600));

        when(profileService.upsert(eq(1L), any(ProfileDtos.UpsertProfile.class), any())).thenReturn(saved);

        MockMultipartFile data = new MockMultipartFile(
                "data", "",
                "application/json",
                "{\"displayName\":\"Alice\",\"bio\":\"Bio\",\"lat\":55.75,\"lon\":37.61,\"age\":25,\"gender\":\"female\",\"lookingFor\":\"male\"}".getBytes()
        );
        MockMultipartFile photo = new MockMultipartFile(
                "photo", "p.jpg", "image/jpeg", new byte[]{1,2,3}
        );

        mvc.perform(multipart("/api/profile/upsert")
                        .file(data)
                        .file(photo)
                        .with(authentication(TestAuth.authWithUserId(1L))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.displayName", is("Alice")))
                .andExpect(jsonPath("$.photoPath", is("/uploads/x.jpg")));
    }

    @Test
    void me_returnsProfileOr404() throws Exception {
        EphemeralProfile me = new EphemeralProfile();
        me.setUserId(1L);
        me.setDisplayName("Me");

        when(profileService.get(1L)).thenReturn(Optional.of(me));
        when(profileService.get(2L)).thenReturn(Optional.empty());

        mvc.perform(get("/api/profile").with(authentication(TestAuth.authWithUserId(1L))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.displayName", is("Me")));

        mvc.perform(get("/api/profile").with(authentication(TestAuth.authWithUserId(2L))))
                .andExpect(status().isNotFound());
    }
}