package org.job.profile.model;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
public class JobQASummaryDto {

    private String id;
    private String summary;
    private LocalDateTime createdAt;
    private LocalDateTime modifiedAt;
}
