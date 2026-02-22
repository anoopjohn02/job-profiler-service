package org.job.profile.service;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.job.profile.data.entities.Job;
import org.job.profile.data.entities.JobQA;
import org.job.profile.data.entities.JobQASummary;
import org.job.profile.data.entities.UserProfile;
import org.job.profile.data.repos.JobQARepo;
import org.job.profile.data.repos.JobQASummaryRepo;
import org.job.profile.model.JobQADto;
import org.job.profile.model.JobQASummaryDto;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class JobQAService {
    private final JobQARepo jobQARepo;
    private final JobQASummaryRepo jobQASummaryRepo;

    private final JobService jobService;
    private final UserService userService;

    @Transactional
    public List<JobQADto> saveQAs(String jobId, String userId, List<JobQADto> dtos) {
        log.info("Saving QAs user {}, job {} ", userId, jobId);
        Job job = jobService.getEntity(jobId);
        UserProfile user = userService.getUserEntity(userId);
        List<JobQA> entities = dtos.stream()
                .map(jobQADto -> toJobQA(job, user, jobQADto))
                .toList();
        return jobQARepo.saveAll(entities).stream()
                .map(this::toDto)
                .toList();
    }

    public List<JobQADto> getQAs(String jobId, String userId) {
        log.info("Fetching QAs user {}, job {}", userId, jobId);
        Job job = jobService.getEntity(jobId);
        UserProfile user = userService.getUserEntity(userId);
        return jobQARepo.findByJobAndUser(job, user).stream()
                .map(this::toDto)
                .toList();
    }

    @Transactional
    public JobQASummaryDto saveQASummary(String jobId, String userId, JobQASummaryDto dto) {
        log.info("Saving QA summary user {}, job {}", userId, jobId);
        Job job = jobService.getEntity(jobId);
        UserProfile user = userService.getUserEntity(userId);
        Optional<JobQASummary> optSummary = getSummaryEntity(jobId, userId);
        JobQASummary summary = optSummary.orElseGet(() -> JobQASummary.builder()
                .job(job)
                .user(user)
                .build());
        summary.setSummary(dto.getSummary());
        return toDto(jobQASummaryRepo.save(summary));
    }

    public JobQASummaryDto getQASummary(String jobId, String userId) {
        log.info("Fetching QA summary user {}, job {}", userId, jobId);
        Optional<JobQASummary> optSummary = getSummaryEntity(jobId, userId);
        if(optSummary.isPresent())
            return toDto(optSummary.get());
        return JobQASummaryDto.builder().build();
    }

    private JobQADto toDto(JobQA qa) {
        return JobQADto.builder()
                .id(qa.getId().toString())
                .qa(qa.getQa())
                .role(qa.getRole())
                .createdAt(qa.getCreatedAt())
                .build();
    }

    private JobQASummaryDto toDto(JobQASummary qa) {
        return JobQASummaryDto.builder()
                .id(qa.getId().toString())
                .summary(qa.getSummary())
                .createdAt(qa.getCreatedAt())
                .modifiedAt(qa.getModifiedAt())
                .build();
    }

    private Optional<JobQASummary> getSummaryEntity(String jobId, String userId) {
        Job job = jobService.getEntity(jobId);
        UserProfile user = userService.getUserEntity(userId);
        JobQASummary summary = jobQASummaryRepo.findByJobAndUserOrderByCreatedAtDesc(job, user);
        if (summary != null) {
           return  Optional.of(summary);
        }
        return Optional.empty();
    }

    private JobQA toJobQA(Job job, UserProfile user, JobQADto dto) {

        return JobQA.builder()
                .job(job)
                .user(user)
                .qa(dto.getQa())
                .role(dto.getRole())
                .build();
    }
}
