package com.sagarstack.api.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;

import java.util.Map;

@FeignClient(name = "core-service", url = "http://localhost:5001")
public interface CoreFeignClient {

    @GetMapping("/api/v1/core/health/nodes")
    Map<String, Object> getLoadBalancerNodes(@RequestHeader("Authorization") String bearerToken);
}
