package com.payflow.ledger.backendcore.infrastructure.persistence.repository.jpa;

import com.payflow.ledger.backendcore.infrastructure.persistence.entity.IdempotencyKeyJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface IdempotencyKeyJpaRepository extends JpaRepository<IdempotencyKeyJpaEntity, String> {
    Optional<IdempotencyKeyJpaEntity> findById(String key);
    boolean existsById(String key);
}
