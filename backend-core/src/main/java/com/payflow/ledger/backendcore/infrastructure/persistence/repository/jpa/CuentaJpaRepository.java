package com.payflow.ledger.backendcore.infrastructure.persistence.repository.jpa;

import com.payflow.ledger.backendcore.infrastructure.persistence.entity.CuentaJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CuentaJpaRepository extends JpaRepository<CuentaJpaEntity, Long> {
    Optional<CuentaJpaEntity> findByNumeroCuenta(String numeroCuenta);
    boolean existsByNumeroCuenta(String numeroCuenta);
}
