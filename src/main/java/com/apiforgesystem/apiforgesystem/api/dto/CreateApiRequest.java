package com.apiforgesystem.apiforgesystem.api.dto;

import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.validator.constraints.URL;

@Getter
@Setter
@NoArgsConstructor
public class CreateApiRequest {

    @NotBlank(message = "Name is required")
    @Size(max = 100, message = "Name must be at most 100 characters")
    private String name;

    @Size(min = 3, max = 50, message = "Slug must be 3 to 50 characters")
    @Pattern(regexp = "^[a-z0-9]+(-[a-z0-9]+)*$",
            message = "Slug may contain only lowercase letters, digits and single hyphens")
    private String slug;

    @Size(max = 500, message = "Description must be at most 500 characters")
    private String description;

    @NotBlank(message = "Base URL is required")
    @URL(message = "Base URL is invalid")
    @Size(max = 255)
    private String baseUrl;

    @NotNull(message = "Rate limit is required")
    @Min(value = 1, message = "Rate limit must be at least 1")
    @Max(value = 10000, message = "Rate limit must be at most 10000")
    private Integer rateLimitPerMinute;
}