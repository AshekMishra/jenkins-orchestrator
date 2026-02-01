package com.orchestrator.jenkins_orchestrator.controllers;

import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Slf4j
public class MetricsController {

    @GetMapping("/health")
    public String getHealth() {
        log.info("Metrics Responding");
        return "Orchestrator is up";
    }
}
