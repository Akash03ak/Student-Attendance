package com.college.attendance.config;

import java.time.Duration;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

import org.springframework.stereotype.Component;

/** Single-process throttle. Use a shared store for multi-instance deployments. */
@Component
public class LoginAttemptGuard {
    private static final int MAX_FAILURES = 5;
    private static final long WINDOW_MILLIS = Duration.ofMinutes(15).toMillis();
    private final ConcurrentHashMap<String, Attempts> attempts = new ConcurrentHashMap<>();

    public boolean isBlocked(String key) {
        Attempts current = attempts.get(key);
        if (current == null) return false;
        if (System.currentTimeMillis() - current.startedAt > WINDOW_MILLIS) {
            attempts.remove(key, current);
            return false;
        }
        return current.count.get() >= MAX_FAILURES;
    }

    public boolean isBlocked(String ip, String username) {
        return isBlocked(key(ip, username));
    }

    public boolean isIpBlocked(String ip) {
        String prefix = ip + "|";
        long now = System.currentTimeMillis();
        attempts.entrySet().removeIf(entry -> now - entry.getValue().startedAt > WINDOW_MILLIS);
        return attempts.entrySet().stream().filter(entry -> entry.getKey().startsWith(prefix))
                .mapToInt(entry -> entry.getValue().count.get()).sum() >= MAX_FAILURES * 3;
    }

    public int recordFailure(String key) {
        long now = System.currentTimeMillis();
        Attempts current = attempts.compute(key, (ignored, previous) ->
                previous == null || now - previous.startedAt > WINDOW_MILLIS
                        ? new Attempts(now) : previous);
        return current.count.incrementAndGet();
    }

    public int recordFailure(String ip, String username) {
        return recordFailure(key(ip, username));
    }

    public void clear(String key) {
        attempts.remove(key);
    }

    public void clear(String ip, String username) {
        attempts.remove(key(ip, username));
    }

    private String key(String ip, String username) {
        return ip + "|" + (username == null ? "" : username.trim().toLowerCase());
    }

    private static final class Attempts {
        private final long startedAt;
        private final AtomicInteger count = new AtomicInteger();
        private Attempts(long startedAt) { this.startedAt = startedAt; }
    }
}
