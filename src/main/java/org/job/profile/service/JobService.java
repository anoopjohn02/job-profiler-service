package org.job.profile.service;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.job.profile.data.entities.Company;
import org.job.profile.data.entities.Job;
import org.job.profile.data.repos.JobRepo;
import org.job.profile.exceptions.ResourceNotFoundException;
import org.job.profile.model.JobAddDto;
import org.job.profile.model.JobDetailsDto;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class JobService {

    private final JobRepo jobRepo;

    private final CompanyService companyService;
    private final UserService userService;

    @Transactional
    public JobDetailsDto createCompanyJob(String companyId, JobAddDto dto, String userId) {
        log.info("Creating a job for company {} user {}", companyId, userId);
        Job job = Job.builder()
                .title(dto.getTitle())
                .url(dto.getUrl())
                .description(dto.getDetails())
                .status("PENDING")
                .company(companyService.getCompanyEntity(companyId))
                .user(userService.getUserEntity(userId))
                .createdBy(UUID.fromString(userId))
                .modifiedBy(UUID.fromString(userId))
                .build();
        job = jobRepo.save(job);
        return toDto(job);
    }

    @Transactional
    public JobDetailsDto updateJob(String jobId, JobAddDto dto, String userId) {
        log.info("Updating job {} user {}", jobId, userId);
        Job job = getEntity(jobId);
        job.setTitle(dto.getTitle());
        job.setDescription(dto.getDetails());
        job.setUrl(dto.getUrl());
        job.setModifiedBy(UUID.fromString(userId));
        return toDto(jobRepo.save(job));
    }

    @Transactional
    public List<JobDetailsDto> getAllJobs(String userId) {
        log.info("Fetching all jobs: user {}", userId);
        return jobRepo.findByUserOrderByModifiedAtDesc(userService.getUserEntity(userId)).stream()
                .map(this::toDto)
                .toList();
    }

    @Transactional
    public List<JobDetailsDto> getAllCompanyJobs(String companyId) {
        log.info("Fetching all company({}) jobs", companyId);
        Company company = companyService.getCompanyEntity(companyId);
        return jobRepo.findByCompany(company).stream()
                .map(this::toDto)
                .toList();
    }

    @Transactional
    public JobDetailsDto getOneJob(String jobId) {
        log.info("Fetching job {}", jobId);
        return toDto(getEntity(jobId));
    }

    @Transactional
    public void deleteOneJob(String jobId, String userId) {
        log.info("Deleting job {} user {}", jobId, userId);
        jobRepo.delete(getEntity(jobId));
    }

    @Transactional
    public JobDetailsDto updateJobStatus(String jobId, String status, String userId) {
        log.info("Updating job {} status {} user {}", jobId, status, userId);
        Job job = getEntity(jobId);
        job.setStatus(status);
        job.setModifiedAt(LocalDateTime.now());
        job.setModifiedBy(UUID.fromString(userId));
        return toDto(jobRepo.save(job));
    }

    public Job getEntity(String jobId) {
        return jobRepo.findById(UUID.fromString(jobId))
                .orElseThrow(
                        () -> new ResourceNotFoundException(
                                String.format("Job with Id %s", jobId))
                );
    }

    private JobDetailsDto toDto(Job job) {
        return JobDetailsDto.builder()
                .companyName(job.getCompany().getName())// todo solve N+1 problem
                .title(job.getTitle())
                .url(job.getUrl())
                .description(job.getDescription())
                .relocation(job.isRelocation())
                .match(job.getMatchPercent())
                .id(job.getId().toString())
                .status(job.getStatus())
                .location("")
                .build();
    }
}
