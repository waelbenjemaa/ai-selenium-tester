package com.qaplatform.seleniumrunner.infrastructure.adapter.out.persistence;

import com.qaplatform.seleniumrunner.domain.model.TestReport;
import com.qaplatform.seleniumrunner.domain.port.out.TestReportRepositoryPort;
import com.qaplatform.seleniumrunner.infrastructure.adapter.out.persistence.entity.TestReportEntity;
import com.qaplatform.seleniumrunner.infrastructure.adapter.out.persistence.mapper.ReportPersistenceMapper;
import com.qaplatform.seleniumrunner.infrastructure.adapter.out.persistence.repository.SpringDataTestReportRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class TestReportPersistenceAdapter implements TestReportRepositoryPort {

    private final SpringDataTestReportRepository repository;
    private final ReportPersistenceMapper mapper;

    public TestReportPersistenceAdapter(
            SpringDataTestReportRepository repository,
            ReportPersistenceMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    @Transactional
    public TestReport save(TestReport report) {
        TestReportEntity entity = repository.findById(report.reportId())
                .orElseGet(TestReportEntity::new);
        mapper.applyToEntity(report, entity);
        TestReportEntity saved = repository.save(entity);
        return mapper.toDomain(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<TestReport> findByExecutionRunId(UUID executionRunId) {
        return repository.findByExecutionRunId(executionRunId).map(mapper::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TestReport> findByProjectId(UUID projectId) {
        return repository.findByProjectIdOrderByStartedAtDesc(projectId).stream()
                .map(mapper::toDomain)
                .toList();
    }
}
