package com.sagarstack.api.infrastructure;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

@Component
@Order(1)
public class LocalLoadBalancer implements Filter {

    public static class ServiceNode {
        public final String nodeId;
        public final AtomicInteger activeConnections = new AtomicInteger(0);
        public ServiceNode(String nodeId) { this.nodeId = nodeId; }
    }

    private final Map<String, List<ServiceNode>> pools = new ConcurrentHashMap<>();

    public LocalLoadBalancer() {
        pools.put("courses", List.of(new ServiceNode("course-svc-1"), new ServiceNode("course-svc-2")));
        pools.put("mentorship", List.of(new ServiceNode("mentorship-svc-1"), new ServiceNode("mentorship-svc-2")));
        pools.put("memberships", List.of(new ServiceNode("membership-svc-1"), new ServiceNode("membership-svc-2")));
        pools.put("apps", List.of(new ServiceNode("apps-svc-1"), new ServiceNode("apps-svc-2")));
        pools.put("events", List.of(new ServiceNode("event-svc-1"), new ServiceNode("event-svc-2")));
        pools.put("core", List.of(new ServiceNode("core-svc-1"), new ServiceNode("core-svc-2")));
        pools.put("auth", List.of(new ServiceNode("auth-svc-1"), new ServiceNode("auth-svc-2")));
    }

    public ServiceNode selectNode(String group) {
        List<ServiceNode> nodes = pools.getOrDefault(group, pools.get("core"));
        return nodes.stream()
                .min(Comparator.comparingInt(n -> n.activeConnections.get()))
                .orElse(nodes.get(0));
    }

    public Map<String, List<ServiceNode>> getPools() {
        return pools;
    }

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest httpReq = (HttpServletRequest) req;
        HttpServletResponse httpRes = (HttpServletResponse) res;
        String path = httpReq.getRequestURI().toLowerCase();

        String group = path.contains("/courses") ? "courses"
                : path.contains("/mentorship") ? "mentorship"
                : path.contains("/memberships") ? "memberships"
                : path.contains("/apps") ? "apps"
                : path.contains("/events") ? "events"
                : path.contains("/auth") ? "auth"
                : "core";

        ServiceNode node = selectNode(group);
        node.activeConnections.incrementAndGet();
        httpRes.setHeader("X-Served-By-Node", node.nodeId);
        try {
            chain.doFilter(req, res);
        } finally {
            node.activeConnections.decrementAndGet();
        }
    }
}
