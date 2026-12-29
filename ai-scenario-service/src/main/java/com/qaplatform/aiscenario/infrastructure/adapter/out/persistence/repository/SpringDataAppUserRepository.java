package com.qaplatform.aiscenario.infrastructure.adapter.out.persistence.repository;

import com.qaplatform.aiscenario.infrastructure.adapter.out.persistence.entity.AppUserEntity;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SpringDataAppUserRepository extends JpaRepository<AppUserEntity, UUID> {
    Optional<AppUserEntity> findByEmailIgnoreCase(String email);
}
