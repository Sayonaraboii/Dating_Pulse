package com.pulse.app.service;



import com.pulse.app.dto.AuthDtos;
import com.pulse.app.entity.User;
import com.pulse.app.repo.UserRepo;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class AuthServiceTest {

    private UserRepo userRepo;
    private JwtService jwtService;
    private AuthService auth;

    @BeforeEach
    void setUp() {
        userRepo = mock(UserRepo.class);
        jwtService = new JwtService("TEST_SECRET_32_BYTES_MIN_LEN_SECRET__", "pulse-app-test", 60);
        auth = new AuthService(userRepo, jwtService); // <-- Без кастов
    }

    @SuppressWarnings("unchecked")
    @Test
    void requestAndVerify_createsUser_andIssuesToken() throws Exception {
        String email = "test@example.com";


        auth.requestCode(new AuthDtos.RequestCode("email", email));

        Field f = AuthService.class.getDeclaredField("codes");
        f.setAccessible(true);
        Map<String,String> codes = (Map<String, String>) f.get(auth);
        String code = codes.get("email:" + email);
        assertNotNull(code);
        assertEquals(6, code.length());

        when(userRepo.findByPhoneOrEmail(email)).thenReturn(Optional.empty());
        when(userRepo.save(any(User.class))).thenAnswer(inv -> {
            User u = inv.getArgument(0);
            Field idF = User.class.getDeclaredField("id");
            idF.setAccessible(true);
            idF.set(u, 77L);
            return u;
        });

        String token = auth.verifyAndIssue(new AuthDtos.VerifyCode("email", email, code));
        assertNotNull(token);

        User existing = new User();
        Field idF = User.class.getDeclaredField("id");
        idF.setAccessible(true);
        idF.set(existing, 77L);
        existing.setPhoneOrEmail(email);
        when(userRepo.findByPhoneOrEmail(email)).thenReturn(Optional.of(existing));

        String token2 = auth.verifyAndIssue(new AuthDtos.VerifyCode("email", email, code));
        assertNotNull(token2);

        verify(userRepo, atLeastOnce()).findByPhoneOrEmail(email);
        verify(userRepo, atLeastOnce()).save(any(User.class));
    }

    @Test
    void verify_invalidCode_throws() {
        String email = "wrong@example.com";
        assertThrows(IllegalArgumentException.class, () ->
                auth.verifyAndIssue(new AuthDtos.VerifyCode("email", email, "000000"))
        );
        verifyNoInteractions(userRepo);
    }
}