package org.job.profile.model;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class JobUserProfileDto {

    private String id;
    private String resume;
    private LocalDateTime createdAt;
    private LocalDateTime modifiedAt;
}
