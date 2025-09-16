package com.pulse.app.controller;


import com.pulse.app.dto.MatchDtos;
import com.pulse.app.entity.MatchEntity;
import com.pulse.app.service.MatchService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/match")
public class MatchController {
    private final MatchService service;
    public MatchController(MatchService service) { this.service = service; }

    private long currentUserId() {
        return Long.parseLong((String) org.springframework.security.core.context.SecurityContextHolder
                .getContext().getAuthentication().getPrincipal());
    }

    @PostMapping("/like")
    public MatchEntity like(@RequestBody MatchDtos.LikeRequest req) {
        return service.like(currentUserId(), req.targetUserId());
    }

    @GetMapping
    public List<MatchEntity> my() { return service.myMatches(currentUserId()); }
}
