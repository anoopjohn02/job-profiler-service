package org.job.profile.mcp;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.job.profile.model.JobQASummaryDto;
import org.job.profile.service.JobQAService;
import org.springaicommunity.mcp.annotation.McpTool;
import org.springaicommunity.mcp.annotation.McpToolParam;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class ChatSummaryTool {

    private final JobQAService jobQAService;

    @McpTool(name = "chat_summary", description = "Get the previous chat history as a summary")
    public String getContext(
            @McpToolParam(description = "Job ID", required = true) String jobId,
            @McpToolParam(description = "User ID", required = true) String userId) {
        log.info("LLM fetching previous chat summary job={}, user={}", jobId, userId);
        JobQASummaryDto qa = jobQAService.getQASummary(jobId, userId);
        return qa.getSummary();
    }
}
