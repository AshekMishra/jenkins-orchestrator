package com.orchestrator.jenkins_orchestrator.enums;

public enum Schedules {
    CUSTOM, LAST;

    public String getScheduleName() {
        return this.name();
    }
}
