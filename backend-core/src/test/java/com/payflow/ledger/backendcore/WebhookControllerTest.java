package com.payflow.ledger.backendcore;

import com.payflow.ledger.backendcore.application.service.impl.WebhookServiceImpl;
import com.payflow.ledger.backendcore.domain.model.WebhookEntregado;
import com.payflow.ledger.backendcore.domain.model.enums.EstadoWebhook;
import com.payflow.ledger.backendcore.domain.port.out.WebhookRepositoryPort;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = com.payflow.ledger.backendcore.infrastructure.web.WebhookController.class)
class WebhookControllerTest {

    @Autowired
    private MockMvc mockMvc;
    @MockBean
    private WebhookServiceImpl webhookService;

    @Test
    void recibirWebhook_debeRetornar200() throws Exception {
        // given
        WebhookEntregado webhook = WebhookEntregado.builder()
                .webhookId("WH-TEST").evento("test").estado(EstadoWebhook.ENTREGADO).build();
        when(webhookService.recibir(any())).thenReturn(webhook);

        // when / then
        mockMvc.perform(post("/api/v1/webhooks")
                .header("Idempotency-Key", "KEY-1")
                .header("X-Signature", "sig")
                .param("webhookId", "WH-TEST")
                .param("evento", "test")
                .param("secret", "secret")
                .content("{\"payload\":true}")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());
    }
}
