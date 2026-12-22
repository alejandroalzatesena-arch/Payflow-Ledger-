package com.payflow.ledger.backendcore.infrastructure.persistence.adapter;

import com.payflow.ledger.backendcore.domain.model.Factura;
import com.payflow.ledger.backendcore.domain.model.enums.EstadoFactura;
import com.payflow.ledger.backendcore.domain.port.out.FacturaRepositoryPort;
import com.payflow.ledger.backendcore.infrastructure.persistence.mapper.FacturaMapper;
import com.payflow.ledger.backendcore.infrastructure.persistence.repository.jpa.FacturaJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class FacturaRepositoryPortImpl implements FacturaRepositoryPort {

    private final FacturaJpaRepository repository;
    private final FacturaMapper mapper;

    @Override
    public void save(Factura factura) {
        repository.save(mapper.toJpa(factura));
    }

    @Override
    public Optional<Factura> findByNumeroFactura(String numeroFactura) {
        return repository.findByNumeroFactura(numeroFactura).map(mapper::toDomain);
    }

    @Override
    public boolean existsByNumeroFactura(String numeroFactura) {
        return repository.existsByNumeroFactura(numeroFactura);
    }

    @Override
    public List<Factura> findByEstado(EstadoFactura estado) {
        return repository.findByEstado(estado).stream().map(mapper::toDomain).toList();
    }

    @Override
    public List<Factura> findAll() {
        return repository.findAll().stream().map(mapper::toDomain).toList();
    }
}
