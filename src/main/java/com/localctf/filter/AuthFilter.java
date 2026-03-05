package com.localctf.filter;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * AuthFilter — Global session guard.
 *
 * Strategy:
 * - Attaches no-cache headers to ALL responses so the browser never
 * serves a stale page from cache after logout or account switch.
 * - Allows unauthenticated access only to a whitelist of public URLs.
 * - Redirects any other unauthenticated request to /login.
 */
@WebFilter("/*")
public class AuthFilter implements Filter {

    /** URLs accessible without being logged in */
    private static final Set<String> PUBLIC_PATHS = new HashSet<>(Arrays.asList(
            "/login",
            "/register",
            "/logout"));

    /** Static resource prefixes that should never be blocked */
    private static final String[] STATIC_PREFIXES = {
            "/assets/", "/favicon"
    };

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse res = (HttpServletResponse) response;

        // 1) Always forbid browser caching for ALL responses
        res.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
        res.setHeader("Pragma", "no-cache");
        res.setDateHeader("Expires", 0);

        String contextPath = req.getContextPath(); // e.g. "/localctf"
        String uri = req.getRequestURI(); // e.g. "/localctf/dashboard"
        String path = uri.substring(contextPath.length()); // e.g. "/dashboard"

        // 2) Always allow static resources
        for (String prefix : STATIC_PREFIXES) {
            if (path.startsWith(prefix)) {
                chain.doFilter(request, response);
                return;
            }
        }

        // 3) Always allow root / index
        if (path.equals("/") || path.isEmpty()) {
            chain.doFilter(request, response);
            return;
        }

        // 4) Check session
        HttpSession session = req.getSession(false);
        boolean loggedIn = session != null && session.getAttribute("user") != null;

        // 5) Public paths: let them through, but redirect logged-in users
        // away from /login or /register (they're already authenticated)
        if (PUBLIC_PATHS.contains(path)) {
            if (loggedIn && (path.equals("/login") || path.equals("/register"))) {
                res.sendRedirect(contextPath + "/dashboard");
                return;
            }
            chain.doFilter(request, response);
            return;
        }

        // 6) Everything else requires authentication
        if (!loggedIn) {
            // Save the originally requested URL so we could redirect back after login
            // (optional)
            res.sendRedirect(contextPath + "/login");
            return;
        }

        // 7) Authenticated — proceed
        chain.doFilter(request, response);
    }

    @Override
    public void destroy() {
    }
}
