package org.job.profile.service;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.job.profile.data.entities.UserProfile;
import org.job.profile.data.repos.UserProfileRepo;
import org.job.profile.exceptions.ResourceNotFoundException;
import org.job.profile.model.LoggedInUser;
import org.job.profile.model.UserProfileDto;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {

    private final UserProfileRepo userProfileRepo;

    @Transactional
    public UserProfileDto saveProfile(UserProfileDto dto, LoggedInUser user) {
        log.info("Saving the user profile {}", user.getId());

        UserProfile profile = userProfileRepo.findById(UUID.fromString(user.getId()))
                        .orElse(
                                UserProfile.builder()
                                        .id(UUID.fromString(user.getId()))
                                        .name(user.getName())
                                        .build());
        profile.setDefaultResume(dto.getDefaultResume());
        profile = userProfileRepo.save(profile);
        return toDto(profile);
    }

    public UserProfileDto getUser(String userId) {
        log.info("Fetching user profile {}", userId);
        return toDto(getUserEntity(userId));
    }

    public UserProfile getUserEntity(String userId) {
        return userProfileRepo.findById(UUID.fromString(userId))
                .orElseThrow(
                        () -> new ResourceNotFoundException(
                                String.format("User with Id %s", userId))
                );
    }

    private UserProfileDto toDto(UserProfile entity) {
        return UserProfileDto.builder()
                .id(entity.getId())
                .name(entity.getName())
                .defaultResume(entity.getDefaultResume())
                .build();
    }
}
