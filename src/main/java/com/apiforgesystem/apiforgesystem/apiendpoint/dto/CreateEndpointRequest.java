package com.apiforgesystem.apiforgesystem.apiendpoint.dto;

import com.apiforgesystem.apiforgesystem.apiendpoint.entity.HttpMethodType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class CreateEndpointRequest {

    @NotNull(message = "HTTP method is required")
    private HttpMethodType httpMethod;

    @NotBlank(message = "Path pattern is required")
    @Size(max = 255, message = "Path pattern must not exceed 255 characters")
    @Pattern(
            regexp = "^/[A-Za-z0-9._~\\-/{}]*$",
            message = "Path must start with '/' and contain only valid characters"
    )
    private String pathPattern;

    @Size(max = 255, message = "Description must not exceed 255 characters")
    private String description;
}