package com.sivamani.qrinvite.core;

import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class TokenServiceTest {

    @Test
    void tokensAreUrlSafeAndUnique() {
        TokenService s = new TokenService();
        Set<String> seen = new HashSet<>();
        for (int i = 0; i < 10_000; i++) {
            String t = s.newToken();
            assertThat(t).hasSize(22).matches("[A-Za-z0-9_-]+");
            assertThat(seen.add(t)).isTrue();
        }
    }

    @Test
    void extractsTokenFromUrlOrBareValue() {
        assertThat(TokenService.extractToken("https://app.example/i/abc123?x=1")).isEqualTo("abc123");
        assertThat(TokenService.extractToken("  abc123 ")).isEqualTo("abc123");
        assertThat(TokenService.extractToken(null)).isEmpty();
    }

    @Test
    void parsesCategoriesLeniently() {
        assertThat(com.sivamani.qrinvite.domain.GuestCategory.parse("v.v.i.p")).isEqualTo(com.sivamani.qrinvite.domain.GuestCategory.VVIP);
        assertThat(com.sivamani.qrinvite.domain.GuestCategory.parse("VIP")).isEqualTo(com.sivamani.qrinvite.domain.GuestCategory.VIP);
        assertThat(com.sivamani.qrinvite.domain.GuestCategory.parse("true")).isEqualTo(com.sivamani.qrinvite.domain.GuestCategory.VIP);
        assertThat(com.sivamani.qrinvite.domain.GuestCategory.parse("Family")).isEqualTo(com.sivamani.qrinvite.domain.GuestCategory.FAMILY);
        assertThat(com.sivamani.qrinvite.domain.GuestCategory.parse("")).isEqualTo(com.sivamani.qrinvite.domain.GuestCategory.GUEST);
    }

    @Test
    void normalisesIndianPhoneNumbers() {
        assertThat(GuestService.normalisePhone("98765 43210")).isEqualTo("+919876543210");
        assertThat(GuestService.normalisePhone("09876543210")).isEqualTo("+919876543210");
        assertThat(GuestService.normalisePhone("+44 7700 900123")).isEqualTo("+447700900123");
    }
}
