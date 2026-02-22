package org.job.profile.data.repos;

import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;
import org.apache.logging.log4j.util.Strings;
import org.job.profile.data.entities.Company;
import org.job.profile.data.entities.FavCompany;
import org.smart.apply.model.CompanyFilter;
import org.springframework.data.jpa.domain.Specification;

public class CompanySpecification {

    public Specification<Company> specification(String userId, CompanyFilter filter) {
        return Specification.allOf(hasSearch(filter.search()),
                hasActive(filter.active()), hasReady(filter.ready()),
                isFavourite(userId, filter.favourite()));
    }

    private Specification<Company> hasSearch(String search) {
        if(Strings.isBlank(search)) {
            return null;
        }
        return (root, query, cb) ->
                        cb.like(cb.lower(root.get("name")),
                                "%" + search.toLowerCase() + "%");
    }

    private Specification<Company> hasActive(boolean active) {
        if(!active) {
            return null;
        }
        return (root, query, cb) ->
                cb.equal(root.get("active"), true);
    }

    private Specification<Company> hasReady(boolean ready) {
        if(!ready) {
            return null;
        }
        return (root, query, cb) ->
                cb.equal(root.get("ready"), true);
    }

    public static Specification<Company> isFavourite(
            String userId, boolean isFavourite
    ) {
        return (root, query, cb) -> {

            if (!isFavourite || userId == null) {
                return null;
            }

            Subquery<Long> subquery = query.subquery(Long.class);
            Root<FavCompany> fav = subquery.from(FavCompany.class);

            subquery.select(fav.get("company").get("id"))
                    .where(
                            cb.equal(fav.get("user").get("id"), userId),
                            cb.equal(fav.get("company").get("id"), root.get("id"))
                    );

            return cb.exists(subquery);
        };
    }
}
