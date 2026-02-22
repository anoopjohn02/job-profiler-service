package org.job.profile.service;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.job.profile.data.entities.Job;
import org.job.profile.data.entities.JobResumeAnalysis;
import org.job.profile.data.entities.UserProfile;
import org.job.profile.data.repos.JobResumeAnalysisRepo;
import org.job.profile.model.JobResumeAnalysisDto;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class JobResumeAnalysisService {

    private final JobResumeAnalysisRepo jobResumeAnalysisRepo;

    private final JobService jobService;
    private final UserService userService;

    @Transactional
    public JobResumeAnalysisDto saveReport(String jobId, String userId, JobResumeAnalysisDto dto) {
        log.info("Saving resume analysis report: job {}, user {}", jobId, userId);
        Job job = jobService.getEntity(jobId);
        UserProfile user = userService.getUserEntity(userId);
        JobResumeAnalysis report = JobResumeAnalysis.builder()
                .job(job)
                .user(user)
                .resume(dto.getResume())
                .jobDescription(dto.getJobDescription())
                .report(dto.getReport())
                .build();
        return toDto(jobResumeAnalysisRepo.save(report));
    }

    public List<JobResumeAnalysisDto> getAllReports(String jobId, String userId) {
        log.info("Fetching all resume analysis reports: job {}, user {}", jobId, userId);
        Job job = jobService.getEntity(jobId);
        UserProfile user = userService.getUserEntity(userId);
        return jobResumeAnalysisRepo.findByJobAndUserOrderByCreatedAtDesc(job, user).stream()
                .map(this::toDto)
                .toList();
    }

    private JobResumeAnalysisDto toDto(JobResumeAnalysis report) {
        return JobResumeAnalysisDto.builder()
                .id(report.getId().toString())
                .resume(report.getResume())
                .jobDescription(report.getJobDescription())
                .report(report.getReport())
                .build();
    }
}
