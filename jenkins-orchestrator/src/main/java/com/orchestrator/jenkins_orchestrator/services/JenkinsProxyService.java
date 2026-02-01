package com.orchestrator.jenkins_orchestrator.services;

import com.orchestrator.jenkins_orchestrator.dtos.BuildRequest;
import com.orchestrator.jenkins_orchestrator.entities.Build;
import com.orchestrator.jenkins_orchestrator.enums.BuildStatus;
import com.orchestrator.jenkins_orchestrator.enums.RequestorRoles;
import com.orchestrator.jenkins_orchestrator.enums.Schedules;
import com.orchestrator.jenkins_orchestrator.repositories.BuildRepository;
import com.orchestrator.jenkins_orchestrator.repositories.RequestorRepository;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@Service
@Slf4j
@RequiredArgsConstructor
public class JenkinsProxyService {

    private final RequestorRepository requestorRepository;
    private final BuildRepository buildRepository;
    private final JenkinsClient jenkinsClient;

    public String processBuild(HttpServletRequest request, BuildRequest buildRequest) {

        var requestorId = UUID.fromString(request.getHeader("requestorId"));
        var authority = getAuthority(requestorId);

        if (authority.equals(RequestorRoles.ADMIN) || authority.equals(RequestorRoles.SERVICE_ADMIN)) {
            scheduleBuild(buildRequest, true, requestorId);
            return "Build by Admin Scheduled";
        }

        if (Objects.requireNonNull(buildRequest.getSchedule()) == Schedules.LAST) {
            // last build requires no approval
            scheduleBuild(buildRequest, false, requestorId);
            return "Re Build Successful";
        } else {
            scheduleBuild(buildRequest, false, requestorId);
            return "Build Schedule Successful";
        }
    }

    private RequestorRoles getAuthority(UUID requestorId) {
        if (requestorId == null) return null;
        return requestorRepository.findById(requestorId).get().getRequestorRole();
    }

    public void scheduleBuild(BuildRequest buildRequest, boolean approved, UUID requestorId) {
        Build build = new Build();
        build.setBuildStatus(approved ? BuildStatus.APPROVED : BuildStatus.SCHEDULED);
        build.setService(buildRequest.getService());
        build.setScheduleTime(buildRequest.getScheduleTime());
        build.setRequestorId(requestorId);
        build.setUpdatedAt(Instant.now());
        buildRepository.save(build);
    }

    public void processBuild(UUID buildId, boolean approved) {

        if (!approved) return;

        Build build = buildRepository.findById(buildId)
                .orElseThrow(() -> new RuntimeException("No scheduled build found"));

        try {
            build.setBuildStatus(BuildStatus.RUNNING);
            build.setExecutedAt(Instant.now());
            build.setUpdatedAt(Instant.now());
            buildRepository.save(build);

            log.info("Build Triggered");
            String queueUrl = jenkinsClient.triggerBuild(build);
            log.info("Build Successful");
            build.setJenkinsQueueUrl(queueUrl);
            buildRepository.save(build);

            CompletableFuture.runAsync(() -> {
                try {
                    log.info("Monitoring Build");
                    monitorBuild(build);
                } catch (Exception e) {
                    log.error("Build monitoring failed", e);
                }
            });

        } catch (Exception e) {
            log.error("Build trigger failed", e);
            build.setBuildStatus(BuildStatus.FAILED);
            build.setCompletedAt(Instant.now());
            buildRepository.save(build);
        }
    }


    public void monitorBuild(Build build) throws InterruptedException {

        Integer buildNo =
                jenkinsClient.waitForBuildNumber(build.getJenkinsQueueUrl());
        log.info("Build Number fetch successful");

        build.setJenkinsBuildNumber(buildNo);

        while (true) {
            String result =
                    jenkinsClient.getBuildResult(build.getService(), buildNo);
            log.info("Build Result::{}", result);

            if (result != null) {

                build.setCompletedAt(Instant.now());

                if (BuildStatus.SUCCESS.name().equalsIgnoreCase(result)) {
                    build.setBuildStatus(BuildStatus.SUCCESS);
                    String commit = jenkinsClient.getGitCommit(build.getService(), buildNo);
                    build.setGitCommit(commit);
                    build.setArtifactVersion(
                            jenkinsClient.getArtifactVersion(build.getService(), buildNo)
                    );
                    buildRepository.save(build);
                    saveAsLastGoodBuild(build);
                } else {
                    build.setBuildStatus(BuildStatus.FAILED);
                    buildRepository.save(build);
                    rollback(build);
                }
                break;
            }
            Thread.sleep(3000);
        }
    }


    public void saveAsLastGoodBuild(Build build) {
        buildRepository.markAllAsNotLatest(build.getService());
        buildRepository.markAsLatest(build.getId());
    }

    public void rollback(Build failedBuild) {

        Build lastGoodBuild =
                buildRepository.findLatestSuccessfulBuild(failedBuild.getService())
                        .orElseThrow(() ->
                                new RuntimeException("No successful build to rollback"));

        lastGoodBuild.setService(failedBuild.getService());
        lastGoodBuild.setRollbackBuild(true);
        lastGoodBuild.setBuildStatus(BuildStatus.ROLL_BACK);
        lastGoodBuild.setScheduleTime(Instant.now());
        lastGoodBuild.setUpdatedAt(Instant.now());

        buildRepository.save(lastGoodBuild);
        log.warn("Triggering roll back");
        jenkinsClient.triggerRollbackBuild(lastGoodBuild);
    }

}
