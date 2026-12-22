package com.payflow.ledger.backendcore.domain.model;

import com.payflow.ledger.backendcore.domain.model.valueobjects.Monto;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Cuenta {
    private Long id;
    private String numeroCuenta;
    private String titular;
    private Monto saldoDisponible;
    private Long version;
}
