package com.college.attendance.config;

import java.io.IOException;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.stereotype.Component;

import com.college.attendance.service.AuditLogService;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class CustomStudentLoginSuccessHandler implements AuthenticationSuccessHandler {
    private final LoginAttemptGuard attempts;
    private final AuditLogService auditLog;
    private final SecurityContextRepository securityContextRepository;

    public CustomStudentLoginSuccessHandler(LoginAttemptGuard attempts, AuditLogService auditLog,
            SecurityContextRepository securityContextRepository) {
        this.attempts = attempts;
        this.auditLog = auditLog;
        this.securityContextRepository = securityContextRepository;
    }

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
            Authentication authentication) throws IOException, ServletException {
        attempts.clear(request.getRemoteAddr(), request.getParameter("username"));
        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(authentication);
        SecurityContextHolder.setContext(context);
        securityContextRepository.saveContext(context, request, response);
        auditLog.record("LOGIN_SUCCESS", "Student", authentication.getName(), "Student login");
        response.sendRedirect("/student/dashboard");
    }
}
