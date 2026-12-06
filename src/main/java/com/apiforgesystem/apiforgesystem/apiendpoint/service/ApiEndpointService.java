package com.apiforgesystem.apiforgesystem.apiendpoint.service;

import com.apiforgesystem.apiforgesystem.apiendpoint.dto.CreateEndpointRequest;
import com.apiforgesystem.apiforgesystem.apiendpoint.dto.EndpointResponse;
import com.apiforgesystem.apiforgesystem.api.entity.Api;
import com.apiforgesystem.apiforgesystem.api.repository.ApiRepository;
import com.apiforgesystem.apiforgesystem.apiendpoint.entity.ApiEndpoint;
import com.apiforgesystem.apiforgesystem.apiendpoint.repository.ApiEndpointRepository;
import com.apiforgesystem.apiforgesystem.common.exception.EndpointAlreadyExistsException;
import com.apiforgesystem.apiforgesystem.common.exception.ForbiddenOperationException;
import com.apiforgesystem.apiforgesystem.common.exception.ResourceNotFoundException;
import com.apiforgesystem.apiforgesystem.user.User;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


@Service
@RequiredArgsConstructor
public class ApiEndpointService {

    private final ApiRepository apiRepository;
    private final ApiEndpointRepository apiEndpointRepository;

    @Transactional
    public EndpointResponse addEndpoint(Long apiId, CreateEndpointRequest request, User caller) {

        Api api = apiRepository.findById(apiId)
                .orElseThrow(() -> new ResourceNotFoundException("API not found"));

        if (!api.getOwner().getId().equals(caller.getId())) {
            throw new ForbiddenOperationException("You do not own this API");
        }

        String path = normalizePath(request.getPathPattern());

        if (apiEndpointRepository.existsByApiIdAndHttpMethodAndPathPattern(
                apiId, request.getHttpMethod(), path)) {
            throw new EndpointAlreadyExistsException("Endpoint already registered for this API");
        }

        ApiEndpoint endpoint = new ApiEndpoint();
        endpoint.setApi(api);
        endpoint.setHttpMethod(request.getHttpMethod());
        endpoint.setPathPattern(path);
        endpoint.setDescription(request.getDescription() == null ? null : request.getDescription().trim());

        ApiEndpoint saved = apiEndpointRepository.save(endpoint);

        return new EndpointResponse(saved.getId(), apiId, saved.getHttpMethod(),
                saved.getPathPattern(), saved.getDescription());
    }

    private String normalizePath(String path) {
        String p = path.trim();
        if (p.length() > 1 && p.endsWith("/")) {
            p = p.substring(0, p.length() - 1);
        }
        return p;
    }
}

