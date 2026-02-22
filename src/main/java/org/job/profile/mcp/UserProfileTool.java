package org.job.profile.mcp;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.job.profile.model.JobUserProfileDto;
import org.job.profile.service.JobUserProfileService;
import org.springaicommunity.mcp.annotation.McpTool;
import org.springaicommunity.mcp.annotation.McpToolParam;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class UserProfileTool {
    private final JobUserProfileService profileService;

    @McpTool(name = "user_resume", description = "Get the user resume")
    public String getContext(
            @McpToolParam(description = "Job ID", required = true) String jobId,
            @McpToolParam(description = "User ID", required = true) String userId) {
        log.info("LLM fetching user profile job={}, user={}", jobId, userId);
        JobUserProfileDto profile = profileService.getJobProfile(jobId, userId);
        return profile.getResume();
    }
}
