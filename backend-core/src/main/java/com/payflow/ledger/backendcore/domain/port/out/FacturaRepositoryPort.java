package com.payflow.ledger.backendcore.domain.port.out;

import com.payflow.ledger.backendcore.domain.model.Factura;
import com.payflow.ledger.backendcore.domain.model.enums.EstadoFactura;

import java.util.List;
import java.util.Optional;

public interface FacturaRepositoryPort {
    void save(Factura factura);
    Optional<Factura> findByNumeroFactura(String numeroFactura);
    boolean existsByNumeroFactura(String numeroFactura);
    List<Factura> findByEstado(EstadoFactura estado);
    List<Factura> findAll();
}
