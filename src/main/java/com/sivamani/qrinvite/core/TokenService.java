package com.sivamani.qrinvite.core;

import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.util.Base64;

/** Generates 128-bit random, URL-safe tokens (22 chars). Unguessable and not enumerable. */
@Service
public class TokenService {
    private static final SecureRandom RANDOM = new SecureRandom();

    public String newToken() {
        byte[] bytes = new byte[16];
        RANDOM.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    /** Pulls the token out of whatever the scanner read: a full invite URL or a bare token. */
    public static String extractToken(String scanned) {
        if (scanned == null) return "";
        String s = scanned.trim();
        int i = s.lastIndexOf("/i/");
        if (i >= 0) s = s.substring(i + 3);
        int q = s.indexOf('?');
        if (q >= 0) s = s.substring(0, q);
        if (s.endsWith("/")) s = s.substring(0, s.length() - 1);
        return s;
    }
}
