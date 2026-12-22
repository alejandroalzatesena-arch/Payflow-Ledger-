package com.payflow.ledger.backendcore.infrastructure.persistence.mapper;

import com.payflow.ledger.backendcore.domain.model.Factura;
import com.payflow.ledger.backendcore.domain.model.valueobjects.Monto;
import com.payflow.ledger.backendcore.domain.model.enums.EstadoFactura;
import com.payflow.ledger.backendcore.infrastructure.persistence.entity.FacturaJpaEntity;
import org.springframework.stereotype.Component;

@Component
public class FacturaMapper {

    public Factura toDomain(FacturaJpaEntity entity) {
        if (entity == null) return null;
        return Factura.builder()
                .id(entity.getId())
                .numeroFactura(entity.getNumeroFactura())
                .clienteId(entity.getClienteId())
                .clienteNombre(entity.getClienteNombre())
                .monto(Monto.of(entity.getMonto(), entity.getMoneda()))
                .estado(entity.getEstado())
                .fechaEmision(entity.getFechaEmision())
                .fechaVencimiento(entity.getFechaVencimiento())
                .fechaPago(entity.getFechaPago())
                .build();
    }

    public FacturaJpaEntity toJpa(Factura domain) {
        if (domain == null) return null;
        return FacturaJpaEntity.builder()
                .id(domain.getId())
                .numeroFactura(domain.getNumeroFactura())
                .clienteId(domain.getClienteId())
                .clienteNombre(domain.getClienteNombre())
                .monto(domain.getMonto() != null ? domain.getMonto().cantidad() : null)
                .moneda(domain.getMonto() != null ? domain.getMonto().moneda() : "USD")
                .estado(domain.getEstado())
                .fechaEmision(domain.getFechaEmision())
                .fechaVencimiento(domain.getFechaVencimiento())
                .fechaPago(domain.getFechaPago())
                .build();
    }
}
