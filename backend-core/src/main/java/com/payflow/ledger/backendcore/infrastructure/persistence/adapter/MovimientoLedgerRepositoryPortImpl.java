package com.payflow.ledger.backendcore.infrastructure.persistence.adapter;

import com.payflow.ledger.backendcore.domain.model.MovimientoLedger;
import com.payflow.ledger.backendcore.domain.port.out.MovimientoLedgerRepositoryPort;
import com.payflow.ledger.backendcore.infrastructure.persistence.mapper.MovimientoLedgerMapper;
import com.payflow.ledger.backendcore.infrastructure.persistence.repository.jpa.MovimientoLedgerJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class MovimientoLedgerRepositoryPortImpl implements MovimientoLedgerRepositoryPort {

    private final MovimientoLedgerJpaRepository repository;
    private final MovimientoLedgerMapper mapper;

    @Override
    public void save(MovimientoLedger movimiento) {
        repository.save(mapper.toJpa(movimiento));
    }

    @Override
    public List<MovimientoLedger> findByCuentaIdOrderByFechaOperacionDesc(Long cuentaId) {
        return repository.findByCuentaIdOrderByFechaOperacionDesc(cuentaId).stream()
                .map(mapper::toDomain).toList();
    }
}
