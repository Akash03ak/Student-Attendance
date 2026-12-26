package com.college.attendance.config;

import java.io.IOException;
import java.time.LocalDateTime;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.stereotype.Component;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import com.college.attendance.service.AuditLogService;

@Component
public class CustomLoginFailureHandler implements AuthenticationFailureHandler{
	
	private static final Logger log= LoggerFactory.getLogger(CustomLoginFailureHandler.class);
	private final LoginAttemptGuard loginAttemptGuard;

	public CustomLoginFailureHandler(LoginAttemptGuard loginAttemptGuard) {
		this.loginAttemptGuard = loginAttemptGuard;
	}

	@Override
	public void onAuthenticationFailure(HttpServletRequest request, HttpServletResponse response,
			AuthenticationException exception) throws IOException, ServletException {
		
		String ip = request.getRemoteAddr();
		String username = request.getParameter("username");
		int failures = loginAttemptGuard.recordFailure(ip, username);
		log.warn("AUDIT time={} actor={} ip={} action=LOGIN_FAILED entity=Authentication entityId=unknown details=reason:{} failuresInWindow:{}",
				LocalDateTime.now(), username, ip,
				exception.getClass().getSimpleName(), failures);
		log.warn("LOGIN_FAILED | USER: {} | IP: {} | TIME: {} | REASON: {} | FAILURES_IN_WINDOW: {}",
				request.getParameter("username"),
				ip,
				LocalDateTime.now(),
				exception.getClass().getSimpleName(), failures);
		
		String loginPage = "/student-login".equals(request.getServletPath()) ? "/student-login" : "/login";
		response.sendRedirect(loginPage + "?error");
		
	}
	
	

}
