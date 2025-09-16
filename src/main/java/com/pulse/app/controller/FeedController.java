package com.pulse.app.controller;


import com.pulse.app.dto.ProfileDtos;
import com.pulse.app.service.FeedService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

;


@RestController
@RequestMapping("/api/feed")
public class FeedController {
    private final FeedService service;
    public FeedController(FeedService service) { this.service = service; }


    @GetMapping("/nearby")
    public List<ProfileDtos.ProfileView> nearby(@RequestParam double lat, @RequestParam double lon) {
        return service.nearby(lat, lon);
    }
}
