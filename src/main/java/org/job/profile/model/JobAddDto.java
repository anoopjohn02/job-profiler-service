package org.job.profile.model;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class JobAddDto {
    @NotNull(message = "Title can't be null")
    @Size(min = 1, message = "Title can't be empty")
    private String title;
    private String url;
    @NotNull(message = "Details can't be null")
    @Size(min = 1, message = "Details can't be empty")
    private String details;
}
