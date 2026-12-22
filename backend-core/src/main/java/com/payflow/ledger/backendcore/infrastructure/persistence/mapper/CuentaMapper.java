package com.payflow.ledger.backendcore.infrastructure.persistence.mapper;

import com.payflow.ledger.backendcore.domain.model.Cuenta;
import com.payflow.ledger.backendcore.domain.model.valueobjects.Monto;
import com.payflow.ledger.backendcore.infrastructure.persistence.entity.CuentaJpaEntity;
import org.springframework.stereotype.Component;

@Component
public class CuentaMapper {

    public Cuenta toDomain(CuentaJpaEntity entity) {
        if (entity == null) return null;
        return Cuenta.builder()
                .id(entity.getId())
                .numeroCuenta(entity.getNumeroCuenta())
                .titular(entity.getTitular())
                .saldoDisponible(Monto.of(entity.getSaldoDisponible(), entity.getMoneda()))
                .version(entity.getVersion())
                .build();
    }

    public CuentaJpaEntity toJpa(Cuenta domain) {
        if (domain == null) return null;
        return CuentaJpaEntity.builder()
                .id(domain.getId())
                .numeroCuenta(domain.getNumeroCuenta())
                .titular(domain.getTitular())
                .saldoDisponible(domain.getSaldoDisponible() != null ? domain.getSaldoDisponible().cantidad() : null)
                .moneda(domain.getSaldoDisponible() != null ? domain.getSaldoDisponible().moneda() : "USD")
                .version(domain.getVersion())
                .build();
    }
}
