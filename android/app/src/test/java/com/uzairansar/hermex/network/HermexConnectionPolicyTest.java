package com.uzairansar.hermex.network;

public final class HermexConnectionPolicyTest {
    public static void main(String[] args) {
        assertAllowed("https://hermes.example.com");
        assertAllowed("http://localhost:8787");
        assertAllowed("http://127.0.0.1:8787");
        assertAllowed("http://100.64.0.1:8787");
        assertAllowed("http://100.127.255.254:8787");

        assertRejected(null);
        assertRejected("");
        assertRejected("ftp://hermes.example.com");
        assertRejected("http://example.com");
        assertRejected("http://100.128.0.1:8787");
        assertRejected("not a url");
    }

    private static void assertAllowed(String url) {
        if (!HermexConnectionPolicy.isAllowedServerUrl(url)) {
            throw new AssertionError("Expected allowed URL: " + url);
        }
    }

    private static void assertRejected(String url) {
        if (HermexConnectionPolicy.isAllowedServerUrl(url)) {
            throw new AssertionError("Expected rejected URL: " + url);
        }
    }
}
