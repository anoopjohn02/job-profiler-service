package org.job.profile.data.repos;

import org.job.profile.data.entities.Job;
import org.job.profile.data.entities.JobQASummary;
import org.job.profile.data.entities.UserProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface JobQASummaryRepo extends JpaRepository<JobQASummary, UUID> {

    JobQASummary findByJobAndUserOrderByCreatedAtDesc(Job job, UserProfile user);
}
