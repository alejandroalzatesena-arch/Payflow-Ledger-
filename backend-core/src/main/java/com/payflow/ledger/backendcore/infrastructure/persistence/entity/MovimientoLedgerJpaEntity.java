package com.payflow.ledger.backendcore.infrastructure.persistence.entity;

import com.payflow.ledger.backendcore.domain.model.enums.TipoMovimiento;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "movimientos_ledger")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MovimientoLedgerJpaEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "cuenta_id", nullable = false)
    private Long cuentaId;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private TipoMovimiento tipo;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal monto;

    @Column(length = 500)
    private String descripcion;

    @Column(name = "referencia_externa", length = 100)
    private String referenciaExterna;

    @Column(name = "saldo_anterior", precision = 19, scale = 2)
    private BigDecimal saldoAnterior;

    @Column(name = "saldo_nuevo", precision = 19, scale = 2)
    private BigDecimal saldoNuevo;

    @Column(name = "fecha_operacion")
    private LocalDateTime fechaOperacion;

    @Column(name = "created_at")
    private LocalDateTime createdAt;
}
