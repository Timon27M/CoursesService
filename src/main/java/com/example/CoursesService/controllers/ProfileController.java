package com.example.CoursesService.controllers;

import com.example.CoursesService.dto.global.DefaultSuccessResponse;
import com.example.CoursesService.dto.profile.requests.AddProfileRequest;
import com.example.CoursesService.services.ProfileService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/profile")
@RequiredArgsConstructor
public class ProfileController {
    private final ProfileService profileService;

    @PostMapping("/add")
    public DefaultSuccessResponse addProfile(@RequestBody AddProfileRequest request) {
        profileService.createOrUpdateProfile(request.bio(), request.avatarUrl());

        return new DefaultSuccessResponse();
    }

}
