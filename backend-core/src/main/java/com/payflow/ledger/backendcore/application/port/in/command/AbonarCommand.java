package com.payflow.ledger.backendcore.application.port.in.command;

public record AbonarCommand(String numeroCuenta, double monto, String descripcion, String referenciaExterna) {}
