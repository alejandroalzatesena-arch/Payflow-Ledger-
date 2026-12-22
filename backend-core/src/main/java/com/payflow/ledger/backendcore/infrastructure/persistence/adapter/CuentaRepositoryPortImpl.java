package com.payflow.ledger.backendcore.infrastructure.persistence.adapter;

import com.payflow.ledger.backendcore.domain.model.Cuenta;
import com.payflow.ledger.backendcore.domain.port.out.CuentaRepositoryPort;
import com.payflow.ledger.backendcore.infrastructure.persistence.mapper.CuentaMapper;
import com.payflow.ledger.backendcore.infrastructure.persistence.repository.jpa.CuentaJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class CuentaRepositoryPortImpl implements CuentaRepositoryPort {

    private final CuentaJpaRepository repository;
    private final CuentaMapper mapper;

    @Override
    public void save(Cuenta cuenta) {
        repository.save(mapper.toJpa(cuenta));
    }

    @Override
    public Optional<Cuenta> findByNumeroCuenta(String numeroCuenta) {
        return repository.findByNumeroCuenta(numeroCuenta).map(mapper::toDomain);
    }

    @Override
    public boolean existsByNumeroCuenta(String numeroCuenta) {
        return repository.existsByNumeroCuenta(numeroCuenta);
    }
}
