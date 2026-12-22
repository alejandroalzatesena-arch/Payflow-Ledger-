package com.payflow.ledger.backendcore.infrastructure.persistence.adapter;

import com.payflow.ledger.backendcore.domain.model.IdempotencyKey;
import com.payflow.ledger.backendcore.domain.port.out.IdempotencyRepositoryPort;
import com.payflow.ledger.backendcore.infrastructure.persistence.entity.IdempotencyKeyJpaEntity;
import com.payflow.ledger.backendcore.infrastructure.persistence.repository.jpa.IdempotencyKeyJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class IdempotencyRepositoryPortImpl implements IdempotencyRepositoryPort {

    private final IdempotencyKeyJpaRepository repository;

    @Override
    public Optional<IdempotencyKey> findByKey(String key) {
        return repository.findById(key).map(e -> new IdempotencyKey(e.getKey(), e.getCreadoEn(), e.getProcesadoEn()));
    }

    @Override
    public void save(IdempotencyKey idempotencyKey) {
        repository.save(new IdempotencyKeyJpaEntity(idempotencyKey.key(), idempotencyKey.creadoEn(), idempotencyKey.procesadoEn()));
    }

    @Override
    public boolean existsByKey(String key) {
        return repository.existsById(key);
    }
}
