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
public class JobResumeAnalysisDto {

    private String id;
    private String resume;
    private String jobDescription;
    private String report;
    private LocalDateTime createdAt;
}
