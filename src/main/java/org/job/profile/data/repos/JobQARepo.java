package org.job.profile.data.repos;

import org.job.profile.data.entities.Job;
import org.job.profile.data.entities.JobQA;
import org.job.profile.data.entities.UserProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface JobQARepo extends JpaRepository<JobQA, UUID> {

    List<JobQA> findByJobAndUser(Job job, UserProfile user);
}
