package com.payflow.ledger.backendcore.domain.port.out;

import com.payflow.ledger.backendcore.domain.model.valueobjects.IdempotencyKey;

import java.util.Optional;

public interface IdempotencyRepositoryPort {
    Optional<IdempotencyKey> findByKey(String key);
    void save(IdempotencyKey idempotencyKey);
    boolean existsByKey(String key);
}
