package com.payflow.ledger.backendcore.domain.port.in;

import com.payflow.ledger.backendcore.application.port.in.command.AnularFacturaCommand;
import com.payflow.ledger.backendcore.application.port.in.command.CrearFacturaCommand;
import com.payflow.ledger.backendcore.application.port.in.command.EmitirFacturaCommand;
import com.payflow.ledger.backendcore.application.port.in.command.PagarFacturaCommand;
import com.payflow.ledger.backendcore.domain.model.Factura;
import com.payflow.ledger.backendcore.domain.model.enums.EstadoFactura;

import java.util.List;

public interface FacturaUseCase {
    Factura crear(CrearFacturaCommand command);
    Factura emitir(EmitirFacturaCommand command);
    Factura pagar(PagarFacturaCommand command);
    Factura anular(AnularFacturaCommand command);
    Factura obtenerPorNumero(String numeroFactura);
    List<Factura> listar();
    List<Factura> listarPorEstado(EstadoFactura estado);
}
