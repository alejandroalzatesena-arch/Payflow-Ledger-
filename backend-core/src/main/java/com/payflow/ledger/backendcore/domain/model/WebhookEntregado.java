package com.payflow.ledger.backendcore.domain.model;

import com.payflow.ledger.backendcore.domain.model.enums.EstadoWebhook;
import lombok.*;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WebhookEntregado {
    private Long id;
    private String webhookId;
    private String evento;
    private String payloadHash;
    private String firmaHmac;
    private EstadoWebhook estado;
    private Integer intentos;
    private LocalDateTime ultimoIntento;
    private String respuesta;
    private String error;
}
