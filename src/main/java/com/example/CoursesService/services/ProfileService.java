package com.example.CoursesService.services;

import com.example.CoursesService.entities.Profile;
import com.example.CoursesService.entities.User;
import com.example.CoursesService.repositoreis.ProfileRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ProfileService {
    private final ProfileRepository profileRepository;
    private final UserService userService;

    public void createOrUpdateProfile(String bio, String avatarUrl) {
        User currentUser = userService.getCurrentUserById();
        Optional<Profile> profile = profileRepository.findByUser(currentUser);
        if (profile.isPresent()) {
            profile.get().setBio(bio);
            profile.get().setAvatarUrl(avatarUrl);
            profileRepository.save(profile.get());
        } else {
            Profile newProfile = new Profile(currentUser, bio, avatarUrl);
            profileRepository.save(newProfile);
        }
    }
}
