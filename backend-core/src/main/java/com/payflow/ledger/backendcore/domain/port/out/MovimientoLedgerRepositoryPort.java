package com.payflow.ledger.backendcore.domain.port.out;

import com.payflow.ledger.backendcore.domain.model.MovimientoLedger;

import java.util.List;

public interface MovimientoLedgerRepositoryPort {
    void save(MovimientoLedger movimiento);
    List<MovimientoLedger> findByCuentaIdOrderByFechaOperacionDesc(Long cuentaId);
}
