package com.college.attendance.service;

import java.time.Instant;

import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

/** Writes security and data-change audit events to the application log. */
@Service
public class AuditLogService {
    private static final Logger AUDIT = LoggerFactory.getLogger("AUDIT");

    public void record(String action, String entity, Object entityId, String details) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String actor = authentication == null ? "anonymous" : authentication.getName();
        AUDIT.info("AUDIT time={} actor={} ip={} action={} entity={} entityId={} details={}",
                Instant.now(), actor, clientIp(), action, entity, entityId, safe(details));
    }

    public static String clientIp() {
        if (RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes attrs) {
            HttpServletRequest request = attrs.getRequest();
            // Do not trust X-Forwarded-For unless the app is behind a configured trusted proxy.
            return request.getRemoteAddr();
        }
        return "system";
    }

    private String safe(String value) {
        return value == null ? "" : value.replace('\n', ' ').replace('\r', ' ');
    }
}
