package com.pulse.app.service;


import com.pulse.app.dto.AuthDtos;
import com.pulse.app.entity.User;
import com.pulse.app.repo.UserRepo;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;


@Service
public class AuthService {
    private final UserRepo users;
    private final JwtService jwtService;
    private final Map<String, String> codes = new ConcurrentHashMap<>();
    private final Random random = new Random();


    public AuthService(UserRepo users, JwtService jwtService) {
        this.users = users; this.jwtService = jwtService;
    }


    public void requestCode(AuthDtos.RequestCode req) {
        String key = req.channel()+":"+req.value();
        String code = String.format("%06d", random.nextInt(1_000_000));
        codes.put(key, code);
        System.out.println("[DEV] OTP for " + key + " = " + code);
    }


    public String verifyAndIssue(AuthDtos.VerifyCode req) {
        String key = req.channel()+":"+req.value();
        String code = codes.get(key);
        if (code == null || !code.equals(req.code())) throw new IllegalArgumentException("Invalid code");
        User user = users.findByPhoneOrEmail(req.value()).orElseGet(() -> {
            User u = new User();
            u.setPhoneOrEmail(req.value());
            return users.save(u);
        });
        return jwtService.issue(String.valueOf(user.getId()));
    }
}
