package org.job.profile.data.repos;

import org.job.profile.data.entities.Job;
import org.job.profile.data.entities.JobResumeAnalysis;
import org.job.profile.data.entities.UserProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface JobResumeAnalysisRepo extends JpaRepository<JobResumeAnalysis, UUID> {

    List<JobResumeAnalysis> findByJobAndUserOrderByCreatedAtDesc(Job job, UserProfile user);
}
