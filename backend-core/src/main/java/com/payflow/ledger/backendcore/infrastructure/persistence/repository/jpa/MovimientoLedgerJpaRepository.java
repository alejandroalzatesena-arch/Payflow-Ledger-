package com.payflow.ledger.backendcore.infrastructure.persistence.repository.jpa;

import com.payflow.ledger.backendcore.infrastructure.persistence.entity.MovimientoLedgerJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MovimientoLedgerJpaRepository extends JpaRepository<MovimientoLedgerJpaEntity, Long> {
    List<MovimientoLedgerJpaEntity> findByCuentaIdOrderByFechaOperacionDesc(Long cuentaId);
}
