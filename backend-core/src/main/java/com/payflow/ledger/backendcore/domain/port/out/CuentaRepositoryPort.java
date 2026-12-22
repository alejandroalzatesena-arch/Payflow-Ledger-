package com.payflow.ledger.backendcore.domain.port.out;

import com.payflow.ledger.backendcore.domain.model.Cuenta;

import java.util.Optional;

public interface CuentaRepositoryPort {
    void save(Cuenta cuenta);
    Optional<Cuenta> findByNumeroCuenta(String numeroCuenta);
    boolean existsByNumeroCuenta(String numeroCuenta);
}
