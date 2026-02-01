package com.orchestrator.jenkins_orchestrator.controllers;

import com.orchestrator.jenkins_orchestrator.services.ApprovalService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@Slf4j
@RestController
@RequiredArgsConstructor
public class ApprovalController {

    private final ApprovalService approvalService;

    @GetMapping("/approve")
    public void approveBuild(@RequestParam UUID buildId, @RequestParam UUID requestorId) {
        log.info("Approval Pending");
        approvalService.approveBuild(buildId, requestorId);
        log.info("Approve updated for build: {}", buildId);
    }
}
