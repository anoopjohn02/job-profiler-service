package org.job.profile.data.entities;

import java.util.UUID;

public interface CompanyProjection {

    UUID getId();
    String getName();
    String getDescription();
    String getCountries();
    boolean isActive();
    boolean isReady();
    boolean isFavourite();
    String getWebsite();
    String getTwitter();
    String getLinkedin();
    String getInstagram();
    String getFacebook();
    String getJobsApi();
    String getCareerUrl();
}
