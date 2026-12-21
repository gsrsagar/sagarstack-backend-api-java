package com.sagarstack.api.infrastructure;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

@Component
@Order(2)
public class RateLimitingFilter implements Filter {

    private static class Window {
        long windowStartMs = System.currentTimeMillis();
        final AtomicInteger count = new AtomicInteger(0);
    }

    private final ConcurrentHashMap<String, Window> buckets = new ConcurrentHashMap<>();
    private static final int MAX_REQUESTS_PER_MINUTE = 120;

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest httpReq = (HttpServletRequest) req;
        HttpServletResponse httpRes = (HttpServletResponse) res;

        String key = httpReq.getRemoteAddr();
        long now = System.currentTimeMillis();
        Window w = buckets.computeIfAbsent(key, k -> new Window());

        synchronized (w) {
            if (now - w.windowStartMs > 60_000) {
                w.windowStartMs = now;
                w.count.set(0);
            }
            if (w.count.incrementAndGet() > MAX_REQUESTS_PER_MINUTE) {
                httpRes.setStatus(429);
                httpRes.setContentType("application/json");
                httpRes.getWriter().write("{\"message\":\"Too Many Requests\"}");
                return;
            }
        }
        chain.doFilter(req, res);
    }
}
