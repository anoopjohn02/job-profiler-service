package org.job.profile.model;

import lombok.Data;

@Data
public class JobResumeAnalysisMessage {

    private String jobId;
    private String userId;
    private JobResumeAnalysisDto analysis;
}
