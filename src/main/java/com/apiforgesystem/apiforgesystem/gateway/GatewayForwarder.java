package com.apiforgesystem.apiforgesystem.gateway;

import com.apiforgesystem.apiforgesystem.common.exception.GatewayException;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;

import java.io.IOException;
import java.io.InputStream;
import java.net.SocketTimeoutException;
import java.net.URI;
import java.net.http.HttpTimeoutException;
import java.util.Set;

@Slf4j
@Component
@RequiredArgsConstructor
public class GatewayForwarder {

    private static final int MAX_RESPONSE_BYTES = 5 * 1024 * 1024;
    private static final Set<String> REQUEST_HEADERS =
            Set.of("content-type", "accept", "accept-language", "user-agent");
    private static final Set<String> RESPONSE_HEADERS =
            Set.of("content-type", "content-language", "cache-control", "etag", "last-modified");

    private final RestClient gatewayRestClient;
    private final UrlSafetyValidator urlSafetyValidator;

    @Value("${app.gateway.shared-secret}")
    private String sharedSecret;

    public record ForwardedResponse(int status, HttpHeaders headers, byte[] body) {}

    public ForwardedResponse forward(String baseUrl, String method, String path,
                                     String query, HttpServletRequest request, byte[] body) {

        urlSafetyValidator.validate(baseUrl);

        String base = baseUrl.endsWith("/") ? baseUrl.substring(0, baseUrl.length() - 1) : baseUrl;
        URI target = URI.create(base + path + (query == null ? "" : "?" + query));

        RestClient.RequestBodySpec spec = gatewayRestClient
                .method(HttpMethod.valueOf(method))
                .uri(target)
                .headers(h -> {
                    var names = request.getHeaderNames();
                    while (names.hasMoreElements()) {
                        String name = names.nextElement();
                        if (REQUEST_HEADERS.contains(name.toLowerCase())) {
                            h.set(name, request.getHeader(name));
                        }
                    }
                    h.set("X-Gateway-Secret", sharedSecret);
                });

        if (body != null && body.length > 0) {
            spec.body(body);
        }

        try {
            return spec.exchange((req, res) -> {
                byte[] data = readLimited(res.getBody());
                HttpHeaders safe = new HttpHeaders();
                res.getHeaders().forEach((name, values) -> {
                    if (RESPONSE_HEADERS.contains(name.toLowerCase())) {
                        safe.addAll(name, values);
                    }
                });
                return new ForwardedResponse(res.getStatusCode().value(), safe, data);
            });
        } catch (ResourceAccessException e) {
            Throwable cause = e.getCause();
            if (cause instanceof HttpTimeoutException || cause instanceof SocketTimeoutException) {
                log.warn("Upstream timeout for {}", target.getHost());
                throw new GatewayException(HttpStatus.GATEWAY_TIMEOUT, "Upstream service timed out");
            }
            log.warn("Upstream unreachable: {}", target.getHost(), e);
            throw new GatewayException(HttpStatus.BAD_GATEWAY, "Upstream service unavailable");
        }
    }

    private byte[] readLimited(InputStream in) throws IOException {
        if (in == null) {
            return new byte[0];
        }
        byte[] data = in.readNBytes(MAX_RESPONSE_BYTES + 1);
        if (data.length > MAX_RESPONSE_BYTES) {
            throw new GatewayException(HttpStatus.BAD_GATEWAY, "Upstream response too large");
        }
        return data;
    }
}
