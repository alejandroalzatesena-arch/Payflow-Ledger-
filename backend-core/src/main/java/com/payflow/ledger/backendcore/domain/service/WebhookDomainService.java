package com.payflow.ledger.backendcore.domain.service;

import com.payflow.ledger.backendcore.domain.model.WebhookEntregado;
import com.payflow.ledger.backendcore.domain.model.enums.EstadoWebhook;
import org.springframework.stereotype.Service;

import java.security.MessageDigest;
import java.time.LocalDateTime;

@Service
public class WebhookDomainService {

    public void validarFirma(String payload, String firmaHmac, String secret) {
        if (firmaHmac == null || !firmaHmac.equals(calcularHmac(payload, secret))) {
            throw new IllegalArgumentException("Firma HMAC inválida");
        }
    }

    public String sha256(String payload) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(payload.getBytes(java.nio.charset.StandardCharsets.UTF_8));
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (Exception e) {
            throw new IllegalStateException("Error calculando hash", e);
        }
    }

    public WebhookEntregado nuevoWebhook(String webhookId, String evento, String payloadHash, String firmaHmac) {
        return WebhookEntregado.builder()
                .webhookId(webhookId)
                .evento(evento)
                .payloadHash(payloadHash)
                .firmaHmac(firmaHmac)
                .estado(EstadoWebhook.PENDIENTE)
                .intentos(0)
                .ultimoIntento(LocalDateTime.now())
                .build();
    }

    public void reintentar(WebhookEntregado webhook) {
        webhook.setIntentos(webhook.getIntentos() == null ? 1 : webhook.getIntentos() + 1);
        webhook.setEstado(EstadoWebhook.PENDIENTE);
        webhook.setUltimoIntento(LocalDateTime.now());
    }

    public void procesarEvento(String evento, String payload) {
        // Procesamiento desacoplado según tipo de evento (pago.recibido, factura.emitida, etc.)
    }

    private String calcularHmac(String payload, String secret) {
        try {
            javax.crypto.Mac mac = javax.crypto.Mac.getInstance("HmacSHA256");
            mac.init(new javax.crypto.spec.SecretKeySpec(secret.getBytes(java.nio.charset.StandardCharsets.UTF_8), "HmacSHA256"));
            byte[] hmac = mac.doFinal(payload.getBytes(java.nio.charset.StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder();
            for (byte b : hmac) {
                String h = Integer.toHexString(0xff & b);
                if (h.length() == 1) hex.append('0');
                hex.append(h);
            }
            return hex.toString();
        } catch (Exception e) {
            throw new IllegalStateException("Error calculando HMAC", e);
        }
    }
}
