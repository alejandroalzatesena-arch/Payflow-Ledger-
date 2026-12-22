package com.payflow.ledger.backendcore.domain.service;

import org.springframework.stereotype.Service;

@Service
public class LedgerDomainService {
    // Libro contable de doble entrada: cada operación genera dos asientos (cargo y abono)
    // registrados como movimientos de ledger sin sobrescribir saldos directamente.
    public void registrarDobleEntrada(String referencia, Monto monto, String cuentaOrigen, String cuentaDestino) {
        // Placeholder extensible para integración con contabilidad externa.
    }
}
