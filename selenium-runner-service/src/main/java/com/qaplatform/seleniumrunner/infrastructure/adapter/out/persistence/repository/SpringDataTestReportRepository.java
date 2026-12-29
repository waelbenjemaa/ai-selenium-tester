package com.qaplatform.seleniumrunner.infrastructure.adapter.out.persistence.repository;

import com.qaplatform.seleniumrunner.infrastructure.adapter.out.persistence.entity.TestReportEntity;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SpringDataTestReportRepository extends JpaRepository<TestReportEntity, UUID> {
    Optional<TestReportEntity> findByExecutionRunId(UUID executionRunId);
    List<TestReportEntity> findByProjectIdOrderByStartedAtDesc(UUID projectId);
}
