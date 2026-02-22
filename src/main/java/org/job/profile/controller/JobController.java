package org.job.profile.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.job.profile.model.JobAddDto;
import org.job.profile.model.JobDetailsDto;
import org.job.profile.model.JobQADto;
import org.job.profile.model.JobResumeAnalysisDto;
import org.job.profile.model.JobUserProfileDto;
import org.job.profile.model.LoggedInUser;
import org.job.profile.service.JobQAService;
import org.job.profile.service.JobResumeAnalysisService;
import org.job.profile.service.JobService;
import org.job.profile.service.JobUserProfileService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/v1/jobs")
@Tag(name = "Job API", description = "Job endpoints")
public class JobController {

    private final JobService jobService;
    private final JobQAService jobQAService;
    private final JobUserProfileService jobUserProfileService;
    private final JobResumeAnalysisService jobResumeAnalysisService;

    @Operation(
            summary = "Fetch all jobs",
            description = "Returns all user jobs"
    )
    @GetMapping
    public List<JobDetailsDto> getAll(@AuthenticationPrincipal LoggedInUser user) {
        return jobService.getAllJobs(user.getId());
    }

    @Operation(
            summary = "Fetch one job",
            description = "Returns one user job"
    )
    @GetMapping("/{jobId}")
    public JobDetailsDto getOne(@PathVariable String jobId) {
        return jobService.getOneJob(jobId);
    }

    @Operation(
            summary = "Fetch all company jobs",
            description = "Returns all company jobs"
    )
    @GetMapping("/company/{companyId}")
    public List<JobDetailsDto> getAllCompanyJobs(@PathVariable String companyId) {
        return jobService.getAllCompanyJobs(companyId);
    }

    @Operation(
            summary = "Delete one job",
            description = "Returns none"
    )
    @DeleteMapping("/{jobId}")
    public void deleteOne(@PathVariable String jobId,
                          @AuthenticationPrincipal LoggedInUser user) {
        jobService.deleteOneJob(jobId, user.getId());
    }

    @Operation(
            summary = "Update job status",
            description = "Update job status and return job details"
    )
    @PatchMapping("/{jobId}/status/{status}")
    public JobDetailsDto updateStatus(
            @PathVariable String jobId, @PathVariable String status,
            @AuthenticationPrincipal LoggedInUser user) {
        return jobService.updateJobStatus(jobId, status, user.getId());
    }

    @Operation(
            summary = "Update job",
            description = "Update job details and return latest one"
    )
    @PutMapping("/{jobId}")
    public JobDetailsDto updateJob(
            @PathVariable String jobId, @RequestBody JobAddDto dto,
            @AuthenticationPrincipal LoggedInUser user) {
        return jobService.updateJob(jobId, dto, user.getId());
    }

    @Operation(
            summary = "Create job",
            description = "Create a job and return details"
    )
    @PostMapping("/company/{companyId}")
    public JobDetailsDto saveCompanyJob(
            @PathVariable String companyId, @RequestBody JobAddDto dto,
            @AuthenticationPrincipal LoggedInUser user) {
        return jobService.createCompanyJob(companyId, dto, user.getId());
    }

    @Operation(
            summary = "Update job resume",
            description = "Update job specific resume"
    )
    @PostMapping("/{jobId}/resume")
    public JobUserProfileDto updateJobResume(
            @PathVariable String jobId, @RequestBody JobUserProfileDto dto,
            @AuthenticationPrincipal LoggedInUser user) {
        return jobUserProfileService.saveJobProfile(jobId, user.getId(), dto);
    }

    @Operation(
            summary = "Get job resume",
            description = "Get job specific resume"
    )
    @GetMapping("/{jobId}/resume")
    public JobUserProfileDto getJobResume(
            @PathVariable String jobId,
            @AuthenticationPrincipal LoggedInUser user) {
        return jobUserProfileService.getJobProfile(jobId, user.getId());
    }

    @Operation(
            summary = "Get resume analysis reports",
            description = "Get all resume analysis reports"
    )
    @GetMapping("/{jobId}/reports")
    public List<JobResumeAnalysisDto> getReports(
            @PathVariable String jobId,
            @AuthenticationPrincipal LoggedInUser user) {
        return jobResumeAnalysisService.getAllReports(jobId, user.getId());
    }

    @Operation(
            summary = "Get job specific queries",
            description = "Get all job specific questions and answers"
    )
    @GetMapping("/{jobId}/qas")
    public List<JobQADto> getQAs(
            @PathVariable String jobId,
            @AuthenticationPrincipal LoggedInUser user) {
        return jobQAService.getQAs(jobId, user.getId());
    }
}
