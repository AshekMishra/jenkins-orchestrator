package com.orchestrator.jenkins_orchestrator.controllers;

import ch.qos.logback.core.util.StringUtil;
import com.orchestrator.jenkins_orchestrator.dtos.BuildRequest;
import com.orchestrator.jenkins_orchestrator.services.JenkinsProxyService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequiredArgsConstructor
public class JenkinsProxyController {

    private final JenkinsProxyService jenkinsProxyService;

    @PostMapping("/build")
    public String buildCommit(HttpServletRequest request, @RequestBody BuildRequest buildRequest) {
        if (StringUtil.isNullOrEmpty(buildRequest.getSchedule().getScheduleName())) {
            return ResponseEntity.badRequest().toString();
        }

        return jenkinsProxyService.processBuild(request, buildRequest);
    }

    @GetMapping("/force-build")
    public String forceBuildCommit(@RequestParam UUID buildId) {
        jenkinsProxyService.processBuild(buildId, true);
        return "Force Build Successful";
    }
}
