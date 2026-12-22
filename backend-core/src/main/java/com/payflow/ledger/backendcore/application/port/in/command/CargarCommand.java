package com.payflow.ledger.backendcore.application.port.in.command;

public record CargarCommand(String numeroCuenta, double monto, String descripcion, String referenciaExterna) {}
