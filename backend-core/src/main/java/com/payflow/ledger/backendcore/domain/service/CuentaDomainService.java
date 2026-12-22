package com.payflow.ledger.backendcore.domain.service;

import com.payflow.ledger.backendcore.domain.model.Cuenta;
import com.payflow.ledger.backendcore.domain.model.MovimientoLedger;
import com.payflow.ledger.backendcore.domain.model.enums.TipoMovimiento;
import com.payflow.ledger.backendcore.domain.model.valueobjects.Monto;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class CuentaDomainService {

    public MovimientoLedger abonar(Cuenta cuenta, Monto monto, String descripcion, String referenciaExterna) {
        Monto saldoAnterior = cuenta.getSaldoDisponible();
        Monto saldoNuevo = saldoAnterior.add(monto);
        cuenta.setSaldoDisponible(saldoNuevo);

        return MovimientoLedger.builder()
                .tipo(TipoMovimiento.ABONO)
                .monto(monto)
                .descripcion(descripcion)
                .referenciaExterna(referenciaExterna)
                .saldoAnterior(saldoAnterior)
                .saldoNuevo(saldoNuevo)
                .fechaOperacion(LocalDateTime.now())
                .build();
    }

    public MovimientoLedger cargar(Cuenta cuenta, Monto monto, String descripcion, String referenciaExterna) {
        Monto saldoAnterior = cuenta.getSaldoDisponible();
        if (saldoAnterior.isGreaterOrEqual(monto) == false) {
            throw new IllegalArgumentException("Saldo insuficiente para el cargo");
        }
        Monto saldoNuevo = saldoAnterior.subtract(monto);
        cuenta.setSaldoDisponible(saldoNuevo);

        return MovimientoLedger.builder()
                .tipo(TipoMovimiento.CARGO)
                .monto(monto)
                .descripcion(descripcion)
                .referenciaExterna(referenciaExterna)
                .saldoAnterior(saldoAnterior)
                .saldoNuevo(saldoNuevo)
                .fechaOperacion(LocalDateTime.now())
                .build();
    }
}
