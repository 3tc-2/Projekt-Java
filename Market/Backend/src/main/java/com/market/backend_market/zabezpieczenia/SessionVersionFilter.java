
package com.market.backend_market.zabezpieczenia;

import com.market.backend_market.magazynKlientow.User_Repo;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

public class SessionVersionFilter extends OncePerRequestFilter {

    private final User_Repo users;

    public SessionVersionFilter(User_Repo users) {
        this.users = users;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getServletPath();

        return path.equals("/api/auth/csrf") ||
                path.equals("/api/auth/login") ||
                path.equals("/api/auth/register") ||
                path.equals("/api/auth/forgot-password") ||
                path.equals("/api/auth/reset-password") ||
                path.equals("/error") ||
                request.getMethod().equalsIgnoreCase("OPTIONS");
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain chain
    ) throws ServletException, IOException {

        Authentication auth =
                SecurityContextHolder.getContext().getAuthentication();

        if (auth != null &&
                auth.isAuthenticated() &&
                !(auth instanceof
                        org.springframework.security.authentication
                                .AnonymousAuthenticationToken)) {

            HttpSession session = request.getSession(false);

            Object stored = session == null
                    ? null
                    : session.getAttribute("SESSION_VERSION");

            boolean valid =
                    stored instanceof Number &&
                            ((Number) stored).longValue()
                                    == users.sessionVersionByLogin(
                                    auth.getName()
                            );

            if (!valid) {

                if (session != null) {
                    session.invalidate();
                }

                SecurityContextHolder.clearContext();

                response.sendError(
                        HttpServletResponse.SC_UNAUTHORIZED,
                        "Sesja wygasla. Zaloguj sie ponownie."
                );
                return;
            }
        }

        chain.doFilter(request, response);
    }
}
