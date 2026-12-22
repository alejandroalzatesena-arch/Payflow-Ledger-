package com.payflow.ledger.backendcore.application.service.impl;

import com.payflow.ledger.backendcore.application.port.in.command.RecibirWebhookCommand;
import com.payflow.ledger.backendcore.domain.model.WebhookEntregado;
import com.payflow.ledger.backendcore.domain.model.enums.EstadoWebhook;
import com.payflow.ledger.backendcore.domain.port.in.WebhookUseCase;
import com.payflow.ledger.backendcore.domain.port.out.FacturaRepositoryPort;
import com.payflow.ledger.backendcore.domain.port.out.IdempotencyRepositoryPort;
import com.payflow.ledger.backendcore.domain.port.out.WebhookRepositoryPort;
import com.payflow.ledger.backendcore.domain.service.WebhookDomainService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class WebhookServiceImpl implements WebhookUseCase {

    private final WebhookRepositoryPort webhookRepository;
    private final IdempotencyRepositoryPort idempotencyRepository;
    private final FacturaRepositoryPort facturaRepository;
    private final WebhookDomainService webhookDomainService;

    @Override
    public List<WebhookEntregado> listar() {
        return webhookRepository.findAll();
    }

    @Override
    public WebhookEntregado recibir(RecibirWebhookCommand command) {
        // Idempotencia: si ya se procesó esta clave, se ignora duplicado
        if (idempotencyRepository.existsByKey(command.idempotencyKey())) {
            return webhookRepository.findByWebhookId(command.webhookId())
                    .orElseThrow(() -> new IllegalStateException("Clave idempotente ya procesada pero webhook no encontrado"));
        }

        // Validar firma HMAC
        webhookDomainService.validarFirma(command.payload(), command.firmaHmac(), command.secret());

        // Persistir webhook entrante
        String payloadHash = webhookDomainService.sha256(command.payload());
        WebhookEntregado webhook = webhookDomainService.nuevoWebhook(command.webhookId(), command.evento(),
                payloadHash, command.firmaHmac());
        webhookRepository.save(webhook);

        // Marcar idempotency key como procesada
        idempotencyRepository.save(new com.payflow.ledger.backendcore.domain.model.IdempotencyKey(
                command.idempotencyKey(), LocalDateTime.now(), LocalDateTime.now()));

        // Procesar negocio según evento
        webhookDomainService.procesarEvento(command.evento(), command.payload());

        webhook.setEstado(EstadoWebhook.ENTREGADO);
        webhook.setUltimoIntento(LocalDateTime.now());
        webhookRepository.save(webhook);
        return webhook;
    }

    @Override
    public void reintentar(String webhookId) {
        WebhookEntregado webhook = webhookRepository.findByWebhookId(webhookId)
                .orElseThrow(() -> new IllegalArgumentException("Webhook no encontrado: " + webhookId));
        webhookDomainService.reintentar(webhook);
        webhookRepository.save(webhook);
    }
}
