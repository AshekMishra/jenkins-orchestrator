package com.orchestrator.jenkins_orchestrator.repositories;

import com.orchestrator.jenkins_orchestrator.entities.Build;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface BuildRepository extends JpaRepository<Build, UUID> {

    Build findByService(String service);

    @Query("""
               SELECT b FROM Build b
               WHERE b.buildStatus = 'APPROVED'
               AND b.scheduleTime <= :now
            """)
    List<Build> findReadyBuilds(Instant now);

    Optional<Build> findTopByServiceOrderByUpdatedAtDesc(String service);

    @Query("""
        select b from Build b
        where b.service = :service
        and b.latestSuccessful = true
    """)
    Optional<Build> findLatestSuccessfulBuild(@Param("service") String service);

    @Modifying
    @Transactional
    @Query("""
        update Build b
        set b.latestSuccessful = false
        where b.service = :service
    """)
    void markAllAsNotLatest(@Param("service") String service);

    @Modifying
    @Transactional
    @Query("""
        update Build b
        set b.latestSuccessful = true
        where b.id = :buildId
    """)
    void markAsLatest(@Param("buildId") UUID buildId);
}
