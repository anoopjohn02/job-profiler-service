package org.job.profile.model;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Builder;
import lombok.Data;

import java.util.UUID;

@Data
@Builder
public class CompanyDto {

    private UUID id;
    @NotNull(message = "Company name can't be null")
    @Size(min = 2, max = 100, message = "Company name must be min 2 characters and max 100 characters")
    private String name;
    private String description;
    @NotNull(message = "Countries can't be null")
    @Size(min = 1, message = "Countries can't be empty")
    private String countries;
    private boolean ready;
    private boolean active;
    private boolean favourite;
    private CompanyLinksDto links;
}
