package org.job.profile.data.repos;

import org.job.profile.data.entities.FavCompany;
import org.job.profile.data.entities.UserFavCompanyId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface FavCompanyRepo extends JpaRepository<FavCompany, UserFavCompanyId> {
    boolean existsByUserIdAndCompanyId(UUID userId, UUID companyId);
}
