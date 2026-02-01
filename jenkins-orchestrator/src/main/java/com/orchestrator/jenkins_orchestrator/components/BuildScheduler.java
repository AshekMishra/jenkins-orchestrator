package com.orchestrator.jenkins_orchestrator.components;

import com.orchestrator.jenkins_orchestrator.entities.Build;
import com.orchestrator.jenkins_orchestrator.enums.BuildStatus;
import com.orchestrator.jenkins_orchestrator.repositories.BuildRepository;
import com.orchestrator.jenkins_orchestrator.services.JenkinsProxyService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

@Slf4j
@EnableScheduling
@Service
@RequiredArgsConstructor
public class BuildScheduler {

    private final BuildRepository buildRepository;
    private final JenkinsProxyService jenkinsProxyService;

    @Scheduled(fixedDelay = 60000)
    @Transactional
    public void triggerScheduledBuilds() {

        Instant now = Instant.now();

        List<Build> builds = buildRepository.findReadyBuilds(now);

        log.info("Schedules to be build -- {}", builds.size());

        for (Build build : builds) {
            try {
                build.setBuildStatus(BuildStatus.RUNNING);
                buildRepository.save(build);

                jenkinsProxyService.processBuild(build.getId(), true);

            } catch (Exception e) {
                build.setBuildStatus(BuildStatus.FAILED);
                buildRepository.save(build);
            }
        }
    }
}

