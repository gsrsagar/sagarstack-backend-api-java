package com.sagarstack.api.controller;

import com.sagarstack.api.client.CoreFeignClient;
import com.sagarstack.api.infrastructure.LocalLoadBalancer;
import com.sagarstack.api.model.Models.*;
import com.sagarstack.api.repository.Repositories.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/core")
public class CoreController {

    private final CorePageRepo pageRepo;
    private final NavigationLinkRepo navRepo;
    private final ContactInquiryRepo contactRepo;
    private final LocalLoadBalancer loadBalancer;
    private final CoreFeignClient coreFeignClient;

    public CoreController(CorePageRepo pageRepo, NavigationLinkRepo navRepo,
                          ContactInquiryRepo contactRepo, LocalLoadBalancer loadBalancer,
                          CoreFeignClient coreFeignClient) {
        this.pageRepo = pageRepo;
        this.navRepo = navRepo;
        this.contactRepo = contactRepo;
        this.loadBalancer = loadBalancer;
        this.coreFeignClient = coreFeignClient;
    }

    @GetMapping("/pages/{slug}")
    public ResponseEntity<CorePageEntity> getPage(@PathVariable String slug) {
        return pageRepo.findBySlug(slug).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/navigation")
    public Map<String, List<NavigationLinkEntity>> getNavigation() {
        var all = navRepo.findAll();
        return Map.of(
                "header", all.stream().filter(l -> "HEADER".equalsIgnoreCase(l.placement)).toList(),
                "footer", all.stream().filter(l -> "FOOTER".equalsIgnoreCase(l.placement)).toList()
        );
    }

    @PostMapping("/contact")
    public ResponseEntity<?> submitContact(@RequestBody ContactInquiryEntity inquiry) {
        var saved = contactRepo.save(inquiry);
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("id", saved.id, "status", saved.status));
    }

    @GetMapping("/health/nodes")
    public Map<String, List<LocalLoadBalancer.ServiceNode>> getNodes() {
        return loadBalancer.getPools();
    }

    @GetMapping("/feign-check")
    public Map<String, Object> feignCheck(@RequestHeader("Authorization") String auth) {
        return coreFeignClient.getLoadBalancerNodes(auth);
    }
}
