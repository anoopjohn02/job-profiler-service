package org.job.profile.model;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class JobDetailsDto {
    private String id;
    private String companyName;
    private String title;
    private String url;
    private String location;
    private int match;
    private boolean relocation;
    private String description;
    private String status;
}
