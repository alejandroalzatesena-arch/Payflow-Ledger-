package com.payflow.ledger.backendcore;

import com.payflow.ledger.backendcore.application.port.in.command.RecibirWebhookCommand;
import com.payflow.ledger.backendcore.application.service.impl.WebhookServiceImpl;
import com.payflow.ledger.backendcore.domain.model.enums.EstadoWebhook;
import com.payflow.ledger.backendcore.domain.port.out.FacturaRepositoryPort;
import com.payflow.ledger.backendcore.domain.port.out.IdempotencyRepositoryPort;
import com.payflow.ledger.backendcore.domain.port.out.WebhookRepositoryPort;
import com.payflow.ledger.backendcore.domain.service.WebhookDomainService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@DataJpaTest
@Import({
        com.payflow.ledger.backendcore.infrastructure.persistence.adapter.WebhookRepositoryPortImpl.class,
        com.payflow.ledger.backendcore.infrastructure.persistence.adapter.IdempotencyRepositoryPortImpl.class,
        com.payflow.ledger.backendcore.infrastructure.persistence.mapper.WebhookMapper.class
})
class WebhookIdempotencyTest {

    @Autowired
    private WebhookRepositoryPort webhookRepository;
    @Autowired
    private IdempotencyRepositoryPort idempotencyRepository;

    @Test
    void mismaIdempotencyKey_noDebeDuplicarWebhook() {
        // given: mocks para dependencias externas
        FacturaRepositoryPort facturaRepo = mock(FacturaRepositoryPort.class);
        WebhookDomainService webhookDomainService = mock(WebhookDomainService.class);
        when(webhookDomainService.validarFirma(any(), any(), any())).thenReturn(void.class.cast(null));
        when(webhookDomainService.sha256(any())).thenReturn("hash-fake");
        when(webhookDomainService.nuevoWebhook(any(), any(), any(), any()))
                .thenAnswer(inv -> {
                    Object[] args = inv.getArguments();
                    return com.payflow.ledger.backendcore.domain.model.WebhookEntregado.builder()
                            .webhookId((String) args[0])
                            .evento((String) args[1])
                            .payloadHash((String) args[2])
                            .firmaHmac((String) args[3])
                            .estado(EstadoWebhook.PENDIENTE)
                            .intentos(0)
                            .build();
                });
        when(webhookDomainService.procesarEvento(any(), any())).thenReturn(void.class.cast(null));

        WebhookServiceImpl service = new WebhookServiceImpl(
                webhookRepository, idempotencyRepository, facturaRepo, webhookDomainService);

        RecibirWebhookCommand cmd = new RecibirWebhookCommand(
                "WH-001", "pago.recibido", "{\"monto\":100}",
                "firma-hmac", "IDEMPOTENCY-KEY-001", "secret");

        // when: dos veces la misma clave
        var w1 = service.recibir(cmd);
        var w2 = service.recibir(cmd);

        // then: mismo webhook, no duplicado
        assertThat(w1.getWebhookId()).isEqualTo(w2.getWebhookId());
        assertThat(webhookRepository.findAll()).hasSize(1);
        assertThat(idempotencyRepository.existsByKey("IDEMPOTENCY-KEY-001")).isTrue();
    }

    @Test
    void estadosWebhook_validos() {
        assertThat(EstadoWebhook.PENDIENTE).isNotNull();
        assertThat(EstadoWebhook.ENTREGADO).isNotNull();
        assertThat(EstadoWebhook.FALLIDO).isNotNull();
    }
}
