package com.payflow.ledger.backendcore.infrastructure.persistence.mapper;

import com.payflow.ledger.backendcore.domain.model.MovimientoLedger;
import com.payflow.ledger.backendcore.domain.model.valueobjects.Monto;
import com.payflow.ledger.backendcore.domain.model.enums.TipoMovimiento;
import com.payflow.ledger.backendcore.infrastructure.persistence.entity.MovimientoLedgerJpaEntity;
import org.springframework.stereotype.Component;

@Component
public class MovimientoLedgerMapper {

    public MovimientoLedger toDomain(MovimientoLedgerJpaEntity entity) {
        if (entity == null) return null;
        return MovimientoLedger.builder()
                .id(entity.getId())
                .cuentaId(entity.getCuentaId())
                .tipo(entity.getTipo())
                .monto(Monto.of(entity.getMonto(), "USD"))
                .descripcion(entity.getDescripcion())
                .referenciaExterna(entity.getReferenciaExterna())
                .saldoAnterior(entity.getSaldoAnterior() != null ? Monto.of(entity.getSaldoAnterior(), "USD") : null)
                .saldoNuevo(entity.getSaldoNuevo() != null ? Monto.of(entity.getSaldoNuevo(), "USD") : null)
                .fechaOperacion(entity.getFechaOperacion())
                .build();
    }

    public MovimientoLedgerJpaEntity toJpa(MovimientoLedger domain) {
        if (domain == null) return null;
        return MovimientoLedgerJpaEntity.builder()
                .id(domain.getId())
                .cuentaId(domain.getCuentaId())
                .tipo(domain.getTipo())
                .monto(domain.getMonto() != null ? domain.getMonto().cantidad() : null)
                .descripcion(domain.getDescripcion())
                .referenciaExterna(domain.getReferenciaExterna())
                .saldoAnterior(domain.getSaldoAnterior() != null ? domain.getSaldoAnterior().cantidad() : null)
                .saldoNuevo(domain.getSaldoNuevo() != null ? domain.getSaldoNuevo().cantidad() : null)
                .fechaOperacion(domain.getFechaOperacion())
                .build();
    }
}
