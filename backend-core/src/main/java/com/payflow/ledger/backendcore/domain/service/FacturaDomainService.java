package com.payflow.ledger.backendcore.domain.service;

import com.payflow.ledger.backendcore.domain.model.Factura;
import com.payflow.ledger.backendcore.domain.model.enums.EstadoFactura;
import com.payflow.ledger.backendcore.domain.model.valueobjects.Monto;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class FacturaDomainService {

    public Factura crear(String numeroFactura, String clienteId, String clienteNombre,
                         Monto monto, String moneda, LocalDateTime fechaVencimiento) {
        return Factura.builder()
                .numeroFactura(numeroFactura)
                .clienteId(clienteId)
                .clienteNombre(clienteNombre)
                .monto(monto != null ? monto : Monto.of(0, moneda))
                .estado(EstadoFactura.BORRADOR)
                .fechaVencimiento(fechaVencimiento)
                .build();
    }

    public void emitir(Factura factura) {
        if (factura.getEstado() != EstadoFactura.BORRADOR) {
            throw new IllegalArgumentException("Solo se pueden emitir facturas en BORRADOR");
        }
        factura.setEstado(EstadoFactura.EMITIDA);
        factura.setFechaEmision(LocalDateTime.now());
    }

    public void pagar(Factura factura, LocalDateTime fechaPago) {
        if (factura.getEstado() != EstadoFactura.EMITIDA) {
            throw new IllegalArgumentException("Solo se pueden pagar facturas EMITIDAS");
        }
        factura.setEstado(EstadoFactura.PAGADA);
        factura.setFechaPago(fechaPago);
    }

    public void anular(Factura factura) {
        if (factura.getEstado() == EstadoFactura.PAGADA) {
            throw new IllegalArgumentException("No se puede anular una factura PAGADA");
        }
        factura.setEstado(EstadoFactura.VENCIDA);
    }
}
