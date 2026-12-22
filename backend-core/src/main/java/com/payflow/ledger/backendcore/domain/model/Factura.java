package com.payflow.ledger.backendcore.domain.model;

import com.payflow.ledger.backendcore.domain.model.enums.EstadoFactura;
import com.payflow.ledger.backendcore.domain.model.valueobjects.Monto;
import lombok.*;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Factura {
    private Long id;
    private String numeroFactura;
    private String clienteId;
    private String clienteNombre;
    private Monto monto;
    private EstadoFactura estado;
    private LocalDateTime fechaEmision;
    private LocalDateTime fechaVencimiento;
    private LocalDateTime fechaPago;
}
