package com.payflow.ledger.backendcore.domain.port.in;

import com.payflow.ledger.backendcore.application.port.in.command.AbonarCommand;
import com.payflow.ledger.backendcore.application.port.in.command.CargarCommand;
import com.payflow.ledger.backendcore.domain.model.Cuenta;
import com.payflow.ledger.backendcore.domain.model.MovimientoLedger;
import com.payflow.ledger.backendcore.domain.model.valueobjects.Monto;

import java.util.List;

public interface CuentaUseCase {
    Cuenta abonar(AbonarCommand command);
    Cuenta cargar(CargarCommand command);
    Monto consultarSaldo(String numeroCuenta);
    List<MovimientoLedger> listarMovimientos(String numeroCuenta);
}
