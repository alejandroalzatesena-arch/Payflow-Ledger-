package com.payflow.ledger.backendcore.infrastructure.persistence.mapper;

import com.payflow.ledger.backendcore.domain.model.WebhookEntregado;
import com.payflow.ledger.backendcore.domain.model.enums.EstadoWebhook;
import com.payflow.ledger.backendcore.infrastructure.persistence.entity.WebhookEntregadoJpaEntity;
import org.springframework.stereotype.Component;

@Component
public class WebhookMapper {

    public WebhookEntregado toDomain(WebhookEntregadoJpaEntity entity) {
        if (entity == null) return null;
        return WebhookEntregado.builder()
                .id(entity.getId())
                .webhookId(entity.getWebhookId())
                .evento(entity.getEvento())
                .payloadHash(entity.getPayloadHash())
                .firmaHmac(entity.getFirmaHmac())
                .estado(entity.getEstado())
                .intentos(entity.getIntentos())
                .ultimoIntento(entity.getUltimoIntento())
                .respuesta(entity.getRespuesta())
                .error(entity.getError())
                .build();
    }

    public WebhookEntregadoJpaEntity toJpa(WebhookEntregado domain) {
        if (domain == null) return null;
        return WebhookEntregadoJpaEntity.builder()
                .id(domain.getId())
                .webhookId(domain.getWebhookId())
                .evento(domain.getEvento())
                .payloadHash(domain.getPayloadHash())
                .firmaHmac(domain.getFirmaHmac())
                .estado(domain.getEstado())
                .intentos(domain.getIntentos())
                .ultimoIntento(domain.getUltimoIntento())
                .respuesta(domain.getRespuesta())
                .error(domain.getError())
                .build();
    }
}
