package com.payflow.ledger.backendcore.application.port.in.command;

import java.time.LocalDateTime;

public record CrearFacturaCommand(String numeroFactura, String clienteId, String clienteNombre,
                                  double monto, String moneda, LocalDateTime fechaVencimiento) {}
