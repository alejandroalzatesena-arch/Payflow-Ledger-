package com.payflow.ledger.backendcore.domain.model;

import com.payflow.ledger.backendcore.domain.model.enums.TipoMovimiento;
import com.payflow.ledger.backendcore.domain.model.valueobjects.Monto;
import lombok.*;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MovimientoLedger {
    private Long id;
    private Long cuentaId;
    private TipoMovimiento tipo;
    private Monto monto;
    private String descripcion;
    private String referenciaExterna;
    private Monto saldoAnterior;
    private Monto saldoNuevo;
    private LocalDateTime fechaOperacion;
}
