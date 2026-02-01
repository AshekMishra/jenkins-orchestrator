package com.orchestrator.jenkins_orchestrator.entities;

import com.orchestrator.jenkins_orchestrator.enums.RequestorRoles;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;
import java.util.UUID;

@Entity
@Table(name = "requestors")
@Getter
@Setter
public class Requestor {
    @Id
    @GeneratedValue
    private UUID requestorId;
    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private RequestorRoles requestorRole;
    @Column(nullable = false)
    private String name;
    private Date updatedAt;
}
