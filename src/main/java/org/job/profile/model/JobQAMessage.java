package org.job.profile.model;

import lombok.Data;

import java.util.List;

@Data
public class JobQAMessage {

    private String jobId;
    private String userId;
    private List<JobQADto> qa;
    private JobQASummaryDto summary;
}
