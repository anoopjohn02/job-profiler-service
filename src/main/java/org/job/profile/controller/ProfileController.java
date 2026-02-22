package org.job.profile.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.job.profile.model.LoggedInUser;
import org.job.profile.model.UserProfileDto;
import org.job.profile.service.UserService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/v1/profile")
@Tag(name = "User Profile API", description = "User Profile endpoints")
public class ProfileController {

    private final UserService userService;

    @Operation(
            summary = "Get User Profile",
            description = "Returns current User Profile"
    )
    @GetMapping
    public UserProfileDto getUserProfile(@AuthenticationPrincipal LoggedInUser user) {
        return userService.getUser(user.getId());
    }

    @Operation(
            summary = "Save profile",
            description = "Save current User Profile."
    )
    @PostMapping
    public UserProfileDto saveProfile(
            @RequestBody @Valid UserProfileDto userProfileDto,
            @AuthenticationPrincipal LoggedInUser user) {
        return userService.saveProfile(userProfileDto, user);
    }
}
