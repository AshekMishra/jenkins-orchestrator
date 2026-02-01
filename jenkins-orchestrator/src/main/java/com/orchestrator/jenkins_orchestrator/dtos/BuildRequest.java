package com.orchestrator.jenkins_orchestrator.dtos;

import com.orchestrator.jenkins_orchestrator.enums.Schedules;
import lombok.Data;

import java.time.Instant;

@Data
public class BuildRequest {
    private Schedules schedule;
    private Instant scheduleTime;
    private String service;
}
