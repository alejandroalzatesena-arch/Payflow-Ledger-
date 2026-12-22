package com.payflow.ledger.backendcore.infrastructure.persistence.repository.jpa;

import com.payflow.ledger.backendcore.domain.model.enums.EstadoFactura;
import com.payflow.ledger.backendcore.infrastructure.persistence.entity.FacturaJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FacturaJpaRepository extends JpaRepository<FacturaJpaEntity, Long> {
    Optional<FacturaJpaEntity> findByNumeroFactura(String numeroFactura);
    boolean existsByNumeroFactura(String numeroFactura);
    List<FacturaJpaEntity> findByEstado(EstadoFactura estado);
}
