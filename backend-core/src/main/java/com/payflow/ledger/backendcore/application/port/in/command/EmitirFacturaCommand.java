package com.payflow.ledger.backendcore.application.port.in.command;

import java.time.LocalDateTime;

public record EmitirFacturaCommand(String numeroFactura, LocalDateTime fechaEmision) {}
