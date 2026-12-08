package com.apiforgesystem.apiforgesystem.api.service;


import com.apiforgesystem.apiforgesystem.api.dto.ApiDetailResponse;
import com.apiforgesystem.apiforgesystem.api.dto.ApiSummaryResponse;
import com.apiforgesystem.apiforgesystem.apiendpoint.dto.EndpointResponse;
import com.apiforgesystem.apiforgesystem.apiendpoint.repository.ApiEndpointRepository;
import com.apiforgesystem.apiforgesystem.common.exception.InvalidRequestException;
import com.apiforgesystem.apiforgesystem.common.exception.InvalidSlugException;
import com.apiforgesystem.apiforgesystem.common.exception.ResourceNotFoundException;
import com.apiforgesystem.apiforgesystem.common.exception.SlugAlreadyExistsException;
import com.apiforgesystem.apiforgesystem.api.dto.ApiResponse;
import com.apiforgesystem.apiforgesystem.api.dto.CreateApiRequest;
import com.apiforgesystem.apiforgesystem.api.entity.Api;
import com.apiforgesystem.apiforgesystem.api.entity.ApiStatus;
import com.apiforgesystem.apiforgesystem.api.repository.ApiRepository;
import com.apiforgesystem.apiforgesystem.user.User;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class ApiService {

    private final ApiRepository apiRepository;
    private static final Set<String> RESERVED_SLUGS = Set.of("admin", "api", "auth", "gateway");

    private static final Set<String> SORTABLE = Set.of("name", "createdAt");

    private final ApiEndpointRepository apiEndpointRepository;


    @Transactional
    public ApiResponse createApi(CreateApiRequest request, User owner) {
        String slug = (request.getSlug() == null || request.getSlug().isBlank())
                ? generateSlug(request.getName())
                : request.getSlug().trim().toLowerCase();

        if (slug.length() < 3) {
            throw new InvalidSlugException("Slug must be at least 3 characters. Please provide one.");
        }
        if (RESERVED_SLUGS.contains(slug)) {
            throw new InvalidSlugException("This slug is reserved");
        }
        if (apiRepository.existsBySlug(slug)) {
            throw new SlugAlreadyExistsException("Slug already taken, please choose another");
        }

        Api api = new Api();
        api.setOwner(owner);
        api.setName(request.getName().trim());
        api.setSlug(slug);
        api.setDescription(request.getDescription() == null ? null : request.getDescription().trim());
        api.setBaseUrl(request.getBaseUrl().trim());
        api.setRateLimitPerMinute(request.getRateLimitPerMinute());
        api.setStatus(ApiStatus.ACTIVE);

        Api saved = apiRepository.save(api);

        return new ApiResponse(saved.getId(), saved.getName(), saved.getSlug(),
                saved.getDescription(), saved.getBaseUrl(), saved.getRateLimitPerMinute(),
                saved.getStatus(), saved.getCreatedAt(), owner.getUsername());
    }

    private String generateSlug(String name) {
        return name.trim().toLowerCase()
                .replaceAll("[^a-z0-9]+", "-")
                .replaceAll("^-+|-+$", "");
    }


    @Transactional(readOnly = true)
    public Page<ApiSummaryResponse> listActiveApis(Pageable pageable) {
        pageable.getSort().forEach(order -> {
            if (!SORTABLE.contains(order.getProperty())) {
                throw new InvalidRequestException("Cannot sort by: " + order.getProperty());
            }
        });
        return apiRepository.findByStatusWithOwner(ApiStatus.ACTIVE, pageable)
                .map(this::toSummary);
    }


    private ApiResponse toResponse(Api api) {
        return new ApiResponse(api.getId(), api.getName(), api.getSlug(),
                api.getDescription(), api.getBaseUrl(), api.getRateLimitPerMinute(),
                api.getStatus(), api.getCreatedAt(), api.getOwner().getUsername());
    }

    private ApiSummaryResponse toSummary(Api api) {
        return new ApiSummaryResponse(api.getId(), api.getName(), api.getSlug(),
                api.getDescription(), "/gateway/" + api.getSlug(),
                api.getRateLimitPerMinute(), api.getStatus(), api.getCreatedAt(),
                api.getOwner().getUsername());
    }

    @Transactional(readOnly = true)
    public ApiDetailResponse getApiDetail(Long id, User caller){
        Api api = apiRepository.findByIdWithOwner(id)
                .orElseThrow(() -> new ResourceNotFoundException("API NOT FOUND"));

        boolean isOwner = api.getOwner().getId().equals(caller.getId());
        if(api.getStatus() != ApiStatus.ACTIVE && !isOwner){
            throw new ResourceNotFoundException("API not Found");
        }

        List<EndpointResponse> endpoints = apiEndpointRepository.findByApiId(id).stream()
                .map(e -> new EndpointResponse(e.getId(), id, e.getHttpMethod(),
                        e.getPathPattern(), e.getDescription()))
                .toList();

        String gatewayUrl = "/gateway/" + api.getSlug();

        return new ApiDetailResponse(api.getId(), api.getName(), api.getSlug(),
                api.getDescription(),
                isOwner ? api.getBaseUrl() : null,
                gatewayUrl,
                api.getRateLimitPerMinute(),
                api.getStatus(), api.getCreatedAt(), api.getOwner().getUsername(), endpoints);
    }



}


