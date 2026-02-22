package org.job.profile.data.repos;

import org.job.profile.data.entities.Job;
import org.job.profile.data.entities.JobUserProfile;
import org.job.profile.data.entities.UserProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface JobUserProfileRepo extends JpaRepository<JobUserProfile, UUID> {
    JobUserProfile findByJobAndUser(Job job, UserProfile user);
}
