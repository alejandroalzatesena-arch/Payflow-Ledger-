package com.payflow.ledger.backendcore.infrastructure.persistence.entity;

import com.payflow.ledger.backendcore.domain.model.enums.EstadoWebhook;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "webhooks_entregados")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WebhookEntregadoJpaEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "webhook_id", unique = true, nullable = false, length = 100)
    private String webhookId;

    @Column(nullable = false, length = 100)
    private String evento;

    @Column(name = "payload_hash", length = 64)
    private String payloadHash;

    @Column(name = "firma_hmac", length = 128)
    private String firmaHmac;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private EstadoWebhook estado = EstadoWebhook.PENDIENTE;

    @Column(nullable = false)
    private Integer intentos = 0;

    @Column(name = "ultimo_intento")
    private LocalDateTime ultimoIntento;

    @Column(columnDefinition = "TEXT")
    private String respuesta;

    @Column(columnDefinition = "TEXT")
    private String error;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}
