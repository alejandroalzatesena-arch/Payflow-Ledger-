package com.payflow.ledger.backendcore.infrastructure.persistence.repository.jpa;

import com.payflow.ledger.backendcore.domain.model.enums.EstadoWebhook;
import com.payflow.ledger.backendcore.infrastructure.persistence.entity.WebhookEntregadoJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface WebhookEntregadoJpaRepository extends JpaRepository<WebhookEntregadoJpaEntity, Long> {
    Optional<WebhookEntregadoJpaEntity> findByWebhookId(String webhookId);
    boolean existsByWebhookId(String webhookId);
    List<WebhookEntregadoJpaEntity> findByEstadoOrderByCreatedAtDesc(EstadoWebhook estado);
    List<WebhookEntregadoJpaEntity> findAllByOrderByCreatedAtDesc();
}
