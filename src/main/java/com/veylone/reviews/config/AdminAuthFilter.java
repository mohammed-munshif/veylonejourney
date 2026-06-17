package com.veylone.reviews.config;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;

/**
 * Requires header "X-Admin-Key" to match the configured admin password for
 * sensitive admin-only operations. Public endpoints (submitting an inquiry,
 * submitting a review, reading destinations/approved reviews) are left open
 * since real customers need to hit them without any key.
 *
 * This is intentionally a single shared-secret check rather than a full
 * user/session system — it matches the existing single-password admin login
 * screen, but now the check actually happens on the server instead of only
 * in the React bundle (where it was previously trivial to bypass).
 */
public class AdminAuthFilter implements Filter {

    private static final Logger log = LoggerFactory.getLogger(AdminAuthFilter.class);

    private final String adminPassword;

    public AdminAuthFilter(String adminPassword) {
        this.adminPassword = adminPassword;
    }

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain) throws IOException, ServletException {
        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) res;

        // Let CORS preflight requests through untouched.
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            chain.doFilter(req, res);
            return;
        }

        if (requiresAdminKey(request.getMethod(), request.getRequestURI())) {
            String providedKey = request.getHeader("X-Admin-Key");
            if (providedKey == null || !providedKey.equals(adminPassword)) {
                log.warn("Blocked unauthorized admin request: {} {}", request.getMethod(), request.getRequestURI());
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                response.setContentType("application/json");
                response.getWriter().write(
                        "{\"success\":false,\"message\":\"Unauthorized: admin key missing or invalid\",\"data\":null}");
                return;
            }
        }

        chain.doFilter(req, res);
    }

    private boolean requiresAdminKey(String method, String path) {
        // Inquiries: listing everyone's data and changing status is admin-only.
        // Creating one (POST /api/inquiries, from the Welcome Modal) stays public.
        if (path.equals("/api/inquiries") && "GET".equalsIgnoreCase(method)) return true;
        if (path.matches("/api/inquiries/\\d+/status")) return true;

        // Destinations: reading the list stays public (used on the site itself);
        // creating/updating/deleting is admin-only.
        if (path.equals("/api/destinations") && "POST".equalsIgnoreCase(method)) return true;
        if (path.matches("/api/destinations/\\d+") && ("PUT".equalsIgnoreCase(method) || "DELETE".equalsIgnoreCase(method))) return true;

        // Reviews: public submission (POST /api/reviews) and the public approved
        // list (GET /api/reviews) stay open; moderation is admin-only.
        if (path.equals("/api/reviews/admin")) return true;
        if (path.matches("/api/reviews/\\d+/approve")) return true;
        if (path.matches("/api/reviews/\\d+") && "DELETE".equalsIgnoreCase(method)) return true;

        return false;
    }
}
