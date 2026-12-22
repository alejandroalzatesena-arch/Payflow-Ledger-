package com.payflow.ledger.backendcore.infrastructure.web;

import com.payflow.ledger.backendcore.application.port.in.command.RecibirWebhookCommand;
import com.payflow.ledger.backendcore.application.service.impl.WebhookServiceImpl;
import com.payflow.ledger.backendcore.domain.model.WebhookEntregado;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/webhooks")
@RequiredArgsConstructor
@Tag(name = "Webhooks", description = "Recepción de webhooks entrantes con idempotencia y HMAC")
public class WebhookController {

    private final WebhookServiceImpl webhookService;

    @PostMapping
    @Operation(summary = "Recibir webhook entrante")
    public ResponseEntity<WebhookEntregado> recibir(
            @RequestHeader("Idempotency-Key") String idempotencyKey,
            @RequestHeader("X-Signature") String firmaHmac,
            @RequestBody String payload,
            @RequestParam String webhookId,
            @RequestParam String evento,
            @RequestParam(defaultValue = "payflow-webhook-secret") String secret) {
        WebhookEntregado webhook = webhookService.recibir(new RecibirWebhookCommand(
                webhookId, evento, payload, firmaHmac, idempotencyKey, secret));
        return ResponseEntity.ok(webhook);
    }

    @GetMapping
    @Operation(summary = "Listar entregas de webhooks")
    public ResponseEntity<List<WebhookEntregado>> listar() {
        return ResponseEntity.ok(webhookService.listar());
    }

    @PostMapping("/{webhookId}/reintentar")
    @Operation(summary = "Reintentar webhook fallido")
    public ResponseEntity<Void> reintentar(@PathVariable String webhookId) {
        webhookService.reintentar(webhookId);
        return ResponseEntity.ok().build();
    }
}
