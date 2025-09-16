package com.pulse.app.controller;


import com.pulse.app.dto.AuthDtos;
import com.pulse.app.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthService authService;


    public AuthController(AuthService authService) { this.authService = authService; }


    @PostMapping("/request-code")
    public ResponseEntity<Void> requestCode(@RequestBody @Valid AuthDtos.RequestCode req) {
// channel: "phone" или "email"; value: сам номер/почта
        authService.requestCode(req);
        return ResponseEntity.ok().build();
    }


    @PostMapping("/verify")
    public AuthDtos.TokenResponse verify(@RequestBody @Valid AuthDtos.VerifyCode req) {
        String token = authService.verifyAndIssue(req);
        return new AuthDtos.TokenResponse(token);
    }
    private long currentUserId() {
        return Long.parseLong((String) org.springframework.security.core.context.SecurityContextHolder
                .getContext().getAuthentication().getPrincipal());
    }
}
