package org.job.profile.data.repos;

import org.job.profile.data.entities.CompanyLinks;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface CompanyLinksRepo extends JpaRepository<CompanyLinks, UUID> {
}
