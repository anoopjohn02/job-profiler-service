package org.job.profile.model;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
public class UserProfileDto {

    private UUID id;
    private String name;
    @NotNull(message = "Default resume can't be null")
    @Size(min = 1, message = "Default resume can't be empty")
    private String defaultResume;
    private LocalDateTime createdAt;
}
