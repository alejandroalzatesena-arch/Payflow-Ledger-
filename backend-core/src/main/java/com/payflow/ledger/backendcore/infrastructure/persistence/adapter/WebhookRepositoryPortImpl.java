package com.payflow.ledger.backendcore.infrastructure.persistence.adapter;

import com.payflow.ledger.backendcore.domain.model.WebhookEntregado;
import com.payflow.ledger.backendcore.domain.model.enums.EstadoWebhook;
import com.payflow.ledger.backendcore.domain.port.out.WebhookRepositoryPort;
import com.payflow.ledger.backendcore.infrastructure.persistence.mapper.WebhookMapper;
import com.payflow.ledger.backendcore.infrastructure.persistence.repository.jpa.WebhookEntregadoJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class WebhookRepositoryPortImpl implements WebhookRepositoryPort {

    private final WebhookEntregadoJpaRepository repository;
    private final WebhookMapper mapper;

    @Override
    public void save(WebhookEntregado webhook) {
        repository.save(mapper.toJpa(webhook));
    }

    @Override
    public Optional<WebhookEntregado> findByWebhookId(String webhookId) {
        return repository.findByWebhookId(webhookId).map(mapper::toDomain);
    }

    @Override
    public boolean existsByWebhookId(String webhookId) {
        return repository.existsByWebhookId(webhookId);
    }

    @Override
    public List<WebhookEntregado> findByEstado(EstadoWebhook estado) {
        return repository.findByEstadoOrderByCreatedAtDesc(estado).stream().map(mapper::toDomain).toList();
    }

    @Override
    public List<WebhookEntregado> findAll() {
        return repository.findAllByOrderByCreatedAtDesc().stream().map(mapper::toDomain).toList();
    }
}
