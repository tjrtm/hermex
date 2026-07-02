package com.uzairansar.hermex.network;

import java.net.URI;
import java.net.URISyntaxException;

/**
 * Connection rules shared by the Android shell before the full networking client is ported.
 */
public final class HermexConnectionPolicy {
    private HermexConnectionPolicy() {}

    public static boolean isAllowedServerUrl(String rawUrl) {
        if (rawUrl == null || rawUrl.trim().isEmpty()) {
            return false;
        }

        URI uri;
        try {
            uri = new URI(rawUrl.trim());
        } catch (URISyntaxException exception) {
            return false;
        }

        String scheme = uri.getScheme();
        String host = uri.getHost();
        if (scheme == null || host == null) {
            return false;
        }

        if ("https".equalsIgnoreCase(scheme)) {
            return true;
        }

        if (!"http".equalsIgnoreCase(scheme)) {
            return false;
        }

        return isLocalhost(host) || isTailscaleIp(host);
    }

    private static boolean isLocalhost(String host) {
        return "localhost".equalsIgnoreCase(host) || "127.0.0.1".equals(host) || "::1".equals(host);
    }

    private static boolean isTailscaleIp(String host) {
        String[] parts = host.split("\\.");
        if (parts.length != 4) {
            return false;
        }

        int first = parseOctet(parts[0]);
        int second = parseOctet(parts[1]);
        return first == 100 && second >= 64 && second <= 127;
    }

    private static int parseOctet(String value) {
        try {
            int octet = Integer.parseInt(value);
            return octet >= 0 && octet <= 255 ? octet : -1;
        } catch (NumberFormatException exception) {
            return -1;
        }
    }
}
