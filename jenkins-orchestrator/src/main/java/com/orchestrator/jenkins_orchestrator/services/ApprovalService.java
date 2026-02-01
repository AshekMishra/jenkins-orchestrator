package com.orchestrator.jenkins_orchestrator.services;

import com.orchestrator.jenkins_orchestrator.enums.BuildStatus;
import com.orchestrator.jenkins_orchestrator.enums.RequestorRoles;
import com.orchestrator.jenkins_orchestrator.repositories.BuildRepository;
import com.orchestrator.jenkins_orchestrator.repositories.RequestorRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class ApprovalService {
    private final BuildRepository buildRepository;
    private final RequestorRepository requestorRepository;

    public void approveBuild(UUID buildId, UUID requestorId) {
        var requestor = requestorRepository.findById(requestorId).get();
        if (requestor.getRequestorRole().equals(RequestorRoles.ADMIN) || requestor.getRequestorRole().equals(RequestorRoles.SERVICE_ADMIN)) {
            log.info("Admin Request");
        } else {
            log.info("Request rejected");
            return;
        }

        var build = buildRepository.findById(buildId).get();
        build.setBuildStatus(BuildStatus.APPROVED);
    }
}
