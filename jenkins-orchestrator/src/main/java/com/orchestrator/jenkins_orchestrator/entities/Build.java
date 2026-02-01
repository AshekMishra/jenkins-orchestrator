package com.orchestrator.jenkins_orchestrator.entities;

import com.orchestrator.jenkins_orchestrator.enums.BuildStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
@Entity
@Table(name = "builds",
        indexes = {
                @Index(name = "idx_build_service", columnList = "service"),
                @Index(name = "idx_build_status", columnList = "buildStatus")
        })
public class Build {

    @Id
    @GeneratedValue
    private UUID id;
    @Column(nullable = false)
    private Instant scheduleTime;
    @Column(nullable = false)
    private String service;
    @Enumerated(EnumType.STRING)
    private BuildStatus buildStatus;
    private UUID requestorId;
    private Instant updatedAt;
    private Instant executedAt;
    private Instant completedAt;
    private String jenkinsQueueUrl;
    private Integer jenkinsBuildNumber;
    private String artifactVersion;
    private String gitCommit;
    @Column(nullable = false)
    private boolean rollbackBuild = false;
    @Column(nullable = false)
    private boolean latestSuccessful = false;
}

