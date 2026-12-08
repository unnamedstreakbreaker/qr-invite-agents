package com.sivamani.qrinvite.web;

import com.sivamani.qrinvite.config.AppProperties;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.security.MessageDigest;
import java.nio.charset.StandardCharsets;

/**
 * Protects host and gate APIs with a shared staff key (X-Staff-Key header).
 * Guest endpoints (/i/**, /api/invite/**) stay public: the unguessable token is the guest's credential.
 * For production, replace with Spring Security + per-staff logins.
 */
@Component
public class StaffKeyFilter extends OncePerRequestFilter {
    private final AppProperties props;

    public StaffKeyFilter(AppProperties props) {
        this.props = props;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String p = request.getRequestURI();
        return !(p.startsWith("/api/host") || p.startsWith("/api/gate") || p.startsWith("/api/agents"));
    }

    @Override
    protected void doFilterInternal(HttpServletRequest req, HttpServletResponse res, FilterChain chain)
            throws ServletException, IOException {
        String key = req.getHeader("X-Staff-Key");
        if (key == null || !MessageDigest.isEqual(key.getBytes(StandardCharsets.UTF_8),
                props.staffKey().getBytes(StandardCharsets.UTF_8))) {
            res.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            res.setContentType("application/json");
            res.getWriter().write("{\"error\":\"Staff key required\"}");
            return;
        }
        chain.doFilter(req, res);
    }
}
