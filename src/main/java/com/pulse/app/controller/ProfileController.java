package com.pulse.app.controller;



import com.pulse.app.dto.ProfileDtos;
import com.pulse.app.entity.EphemeralProfile;
import com.pulse.app.service.ProfileService;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;


@RestController
@RequestMapping("/api/profile")
public class ProfileController {
    private final ProfileService service;


    public ProfileController(ProfileService service) { this.service = service; }


    private long currentUserId() {
        return Long.parseLong((String) org.springframework.security.core.context.SecurityContextHolder
                .getContext().getAuthentication().getPrincipal());
    }


    @PostMapping(value = "/upsert", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public EphemeralProfile upsert(@RequestPart("data") @Valid ProfileDtos.UpsertProfile data,
                                   @RequestPart(value = "photo", required = false) MultipartFile photo) throws Exception {
        return service.upsert(currentUserId(), data, photo);
    }


    @GetMapping
    public ResponseEntity<?> me() {
        return service.get(currentUserId())
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

}
