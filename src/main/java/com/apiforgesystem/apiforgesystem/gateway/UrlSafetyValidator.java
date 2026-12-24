package com.apiforgesystem.apiforgesystem.gateway;

import com.apiforgesystem.apiforgesystem.common.exception.GatewayException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import java.net.InetAddress;
import java.net.URI;
import java.net.UnknownHostException;

@Slf4j
@Component
public class UrlSafetyValidator {

    @Value("${app.gateway.allow-private-hosts:false}")
    private boolean allowPrivateHosts;

    public void validate(String baseUrl) {
        URI uri;
        try {
            uri = URI.create(baseUrl);
        } catch (IllegalArgumentException e) {
            throw unreachable("Invalid base URL: " + baseUrl);
        }

        String scheme = uri.getScheme();
        if (scheme == null || !(scheme.equalsIgnoreCase("http") || scheme.equalsIgnoreCase("https"))) {
            throw unreachable("Blocked scheme: " + scheme);
        }

        String host = uri.getHost();
        if (host == null) {
            throw unreachable("No host in base URL");
        }

        if (allowPrivateHosts) {
            return;
        }

        try {
            for (InetAddress address : InetAddress.getAllByName(host)) {
                if (isBlocked(address)) {
                    throw unreachable("Blocked address " + address + " for host " + host);
                }
            }
        } catch (UnknownHostException e) {
            throw unreachable("Unknown host " + host);
        }
    }

    private boolean isBlocked(InetAddress a) {
        if (a.isAnyLocalAddress() || a.isLoopbackAddress() || a.isLinkLocalAddress()
                || a.isSiteLocalAddress() || a.isMulticastAddress()) {
            return true;
        }
        byte[] b = a.getAddress();
        return b.length == 16 && (b[0] & 0xfe) == 0xfc;   // IPv6 unique local fc00::/7
    }

    private GatewayException unreachable(String logMessage) {
        log.warn("SSRF check failed: {}", logMessage);        // details stay in the server log
        return new GatewayException(HttpStatus.BAD_GATEWAY, "Upstream service unavailable");
    }
}