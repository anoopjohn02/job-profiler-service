package org.job.profile.service;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.job.profile.data.entities.Job;
import org.job.profile.data.entities.JobUserProfile;
import org.job.profile.data.entities.UserProfile;
import org.job.profile.data.repos.JobUserProfileRepo;
import org.job.profile.model.JobUserProfileDto;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class JobUserProfileService {

    private final JobUserProfileRepo jobUserProfileRepo;

    private final JobService jobService;
    private final UserService userService;

    @Transactional
    public JobUserProfileDto saveJobProfile(String jobId, String userId, JobUserProfileDto dto) {
        log.info("Saving job specific user profile {}", userId);
        Optional<JobUserProfile> optProfile = getEntity(jobId, userId);
        JobUserProfile profile = optProfile.orElseGet(() -> JobUserProfile.builder()
                .job(jobService.getEntity(jobId))
                .user(userService.getUserEntity(userId))
                .build());
        profile.setResume(dto.getResume());
        return toDto(jobUserProfileRepo.save(profile));
    }

    public JobUserProfileDto getJobProfile(String jobId, String userId) {
        log.info("Fetching user{} job{} profile", userId, jobId);
        Optional<JobUserProfile> optProfile = getEntity(jobId, userId);
        if (optProfile.isPresent()) {
            return toDto(optProfile.get());
        } else {
            return JobUserProfileDto.builder().build();
        }
    }

    private Optional<JobUserProfile> getEntity(String jobId, String userId) {
        Job job = jobService.getEntity(jobId);
        UserProfile user = userService.getUserEntity(userId);
        JobUserProfile profile = jobUserProfileRepo.findByJobAndUser(job, user);
        if(profile != null) {
            return Optional.of(profile);
        }
        return Optional.empty();
    }

    private JobUserProfileDto toDto(JobUserProfile profile) {
        return JobUserProfileDto.builder()
                .resume(profile.getResume())
                .createdAt(profile.getCreatedAt())
                .modifiedAt(profile.getModifiedAt())
                .build();
    }
}
