package org.job.profile.model;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class CompanyLinksDto {

    private String website;
    private String facebook;
    private String linkedin;
    private String twitter;
    private String instagram;
    private String careerUrl;
    private String jobsApi;
}
