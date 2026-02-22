package org.job.profile.mcp;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.job.profile.model.JobDetailsDto;
import org.job.profile.service.JobService;
import org.springaicommunity.mcp.annotation.McpTool;
import org.springaicommunity.mcp.annotation.McpToolParam;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class JobDescriptionTool {

    private final JobService jobService;

    @McpTool(name = "job_description", description = "Get the job description")
    public String getContext(@McpToolParam(description = "Job ID", required = true) String jobId) {
        log.info("LLM fetching job description, jobId={}", jobId);
        JobDetailsDto job = jobService.getOneJob(jobId);
        return job.getDescription();
    }
}
