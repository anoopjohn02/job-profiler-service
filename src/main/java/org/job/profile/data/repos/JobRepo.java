package org.job.profile.data.repos;

import org.job.profile.data.entities.Company;
import org.job.profile.data.entities.Job;
import org.job.profile.data.entities.UserProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface JobRepo extends JpaRepository<Job, UUID> {

    List<Job> findByUserOrderByModifiedAtDesc(UserProfile user);
    List<Job> findByCompany(Company company);
}
