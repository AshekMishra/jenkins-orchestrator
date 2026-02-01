package com.orchestrator.jenkins_orchestrator.repositories;

import com.orchestrator.jenkins_orchestrator.entities.Requestor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface RequestorRepository extends JpaRepository<Requestor, UUID> {
}
