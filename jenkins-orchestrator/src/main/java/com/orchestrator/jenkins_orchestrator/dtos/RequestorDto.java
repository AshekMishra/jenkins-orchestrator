package com.orchestrator.jenkins_orchestrator.dtos;

import com.orchestrator.jenkins_orchestrator.enums.RequestorRoles;
import lombok.Data;

@Data
public class RequestorDto {
    private RequestorRoles requestorRole;
    private String name;
}
