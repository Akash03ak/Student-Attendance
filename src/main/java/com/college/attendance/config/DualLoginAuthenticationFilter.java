package com.college.attendance.config;

import java.io.IOException;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/** Routes staff/admin and student form logins through distinct authentication managers. */
public class DualLoginAuthenticationFilter extends UsernamePasswordAuthenticationFilter {
    private final AuthenticationManager staffManager;
    private final AuthenticationManager studentManager;

    public DualLoginAuthenticationFilter(AuthenticationManager staffManager, AuthenticationManager studentManager,
            CustomLoginFailureHandler failureHandler, CustomStudentLoginSuccessHandler studentSuccessHandler,
            LoginAttemptGuard attempts, SecurityContextRepository contextRepository) {
        this.staffManager = staffManager;
        this.studentManager = studentManager;
        setFilterProcessesUrl("/login");
        setAuthenticationFailureHandler(failureHandler);
        setAuthenticationSuccessHandler((request, response, authentication) -> {
            attempts.clear(request.getRemoteAddr(), request.getParameter("username"));
            response.sendRedirect("/redirect-dashboard");
        });
        // Retain handler for delegated student success.
        this.studentSuccessHandler = studentSuccessHandler;
        setUsernameParameter("username");
        setPasswordParameter("password");
        setSecurityContextRepository(contextRepository);
    }

    private final CustomStudentLoginSuccessHandler studentSuccessHandler;

    @Override
    public Authentication attemptAuthentication(HttpServletRequest request, HttpServletResponse response)
            throws AuthenticationException {
        String username = obtainUsername(request);
        String password = obtainPassword(request);
        if (username == null) username = "";
        if (password == null) password = "";
        username = username.trim();
        UsernamePasswordAuthenticationToken token = UsernamePasswordAuthenticationToken.unauthenticated(username, password);
        setDetails(request, token);
        AuthenticationManager manager = "/student-login".equals(request.getServletPath()) ? studentManager : staffManager;
        return manager.authenticate(token);
    }

    @Override
    protected boolean requiresAuthentication(HttpServletRequest request, HttpServletResponse response) {
        String path = request.getServletPath();
        return "POST".equalsIgnoreCase(request.getMethod())
                && ("/login".equals(path) || "/student-login".equals(path));
    }

    @Override
    protected void successfulAuthentication(HttpServletRequest request, HttpServletResponse response,
            jakarta.servlet.FilterChain chain, Authentication authResult) throws IOException, ServletException {
        if ("/student-login".equals(request.getServletPath())) {
            studentSuccessHandler.onAuthenticationSuccess(request, response, authResult);
            return;
        }
        super.successfulAuthentication(request, response, chain, authResult);
    }
}
