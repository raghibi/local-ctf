package com.localctf.filter;

import com.localctf.model.User;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.FilterConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;

@WebFilter("/admin/*")
public class AdminFilter implements Filter {

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse res = (HttpServletResponse) response;
        HttpSession session = req.getSession(false);

        boolean isUserLoggedIn = (session != null && session.getAttribute("user") != null);

        if (isUserLoggedIn) {
            User user = (User) session.getAttribute("user");
            // Use isAdmin() to compare Role enum correctly (avoids Role vs String mismatch)
            if (user.isAdmin()) {
                // Prevent caching of admin pages
                res.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
                res.setHeader("Pragma", "no-cache");
                res.setDateHeader("Expires", 0);
                chain.doFilter(request, response);
                return;
            }
        }

        // Redirect non-admin or unauthenticated users
        res.sendRedirect(req.getContextPath() + "/dashboard");
    }

    @Override
    public void destroy() {
    }
}
