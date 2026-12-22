package com.payflow.ledger.backendcore.domain.port.out;

import com.payflow.ledger.backendcore.domain.model.WebhookEntregado;
import com.payflow.ledger.backendcore.domain.model.enums.EstadoWebhook;

import java.util.List;
import java.util.Optional;

public interface WebhookRepositoryPort {
    void save(WebhookEntregado webhook);
    Optional<WebhookEntregado> findByWebhookId(String webhookId);
    boolean existsByWebhookId(String webhookId);
    List<WebhookEntregado> findByEstado(EstadoWebhook estado);
    List<WebhookEntregado> findAll();
}
