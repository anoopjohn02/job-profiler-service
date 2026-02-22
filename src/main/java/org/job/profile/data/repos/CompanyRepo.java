package org.job.profile.data.repos;

import jakarta.annotation.Nullable;
import org.job.profile.data.entities.Company;
import org.job.profile.data.entities.CompanyProjection;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface CompanyRepo extends JpaRepository<Company, UUID>,
        JpaSpecificationExecutor<Company> {

    @Query("""
        SELECT
            c.id as id,
            c.name as name,
            c.description as description,
            c.countries as countries,
            c.ready as ready,
            c.active as active,
            li.website as website,
            li.facebook as facebook,
            li.linkedin as linkedin,
            li.twitter as twitter,
            li.instagram as instagram,
            li.careerUrl as careerUrl,
            li.jobsApi as jobsApi,
            exists (select 1 from FavCompany ufc where ufc.user.id = :userId and ufc.company.id = c.id) as favourite
            FROM Company as c
            join CompanyLinks as li on li.company.id=c.id
            WHERE
            (:search IS NULL OR (
                    lower(c.name) LIKE lower(concat('%', :search, '%')) OR
                    lower(c.countries) LIKE lower(concat('%', :search, '%'))
                    )
            )
            AND (:isActive IS NULL OR (
                    (:isActive = true AND c.active = true) OR
                    (:isActive = false AND c.active = false)
                )
            )
            AND (:isReady IS NULL OR (
                    (:isReady = true AND c.ready = true) OR
                    (:isReady = false AND c.ready = false)
                )
            )
            AND (:isFavourite IS NULL OR (
              (:isFavourite = true AND exists (
                  select 1 from FavCompany ufc
                  where ufc.user.id = :userId and ufc.company.id = c.id
              )) OR
              (:isFavourite = false AND not exists (
                  select 1 from FavCompany ufc
                  where ufc.user.id = :userId and ufc.company.id = c.id
              ))
            )
         )
    """)
    Page<CompanyProjection> findBy(@Param("userId") UUID userId,
                                   @Param("search") String search,
                                   @Param("isActive") Boolean active,
                                   @Param("isReady") Boolean ready,
                                   @Param("isFavourite") Boolean favourite,
                                   Pageable pageable);
}
