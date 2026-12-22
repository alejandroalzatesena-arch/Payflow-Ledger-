package com.payflow.ledger.backendcore.application.port.in.command;

import java.time.LocalDateTime;

public record PagarFacturaCommand(String numeroFactura, LocalDateTime fechaPago) {}
