package com.payflow.ledger.backendcore.application.service.impl;

import com.payflow.ledger.backendcore.application.port.in.command.AnularFacturaCommand;
import com.payflow.ledger.backendcore.application.port.in.command.CrearFacturaCommand;
import com.payflow.ledger.backendcore.application.port.in.command.EmitirFacturaCommand;
import com.payflow.ledger.backendcore.application.port.in.command.PagarFacturaCommand;
import com.payflow.ledger.backendcore.domain.model.Factura;
import com.payflow.ledger.backendcore.domain.model.enums.EstadoFactura;
import com.payflow.ledger.backendcore.domain.port.in.FacturaUseCase;
import com.payflow.ledger.backendcore.domain.port.out.FacturaRepositoryPort;
import com.payflow.ledger.backendcore.domain.service.FacturaDomainService;
import com.payflow.ledger.backendcore.domain.service.LedgerDomainService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class FacturaServiceImpl implements FacturaUseCase {

    private final FacturaRepositoryPort facturaRepository;
    private final FacturaDomainService facturaDomainService;
    private final LedgerDomainService ledgerDomainService;

    @Override
    public Factura crear(CrearFacturaCommand command) {
        Factura factura = facturaDomainService.crear(command.numeroFactura(), command.clienteId(), command.clienteNombre(),
                command.monto(), command.moneda(), command.fechaVencimiento());
        facturaRepository.save(factura);
        return factura;
    }

    @Override
    public Factura emitir(EmitirFacturaCommand command) {
        Factura factura = facturaRepository.findByNumeroFactura(command.numeroFactura())
                .orElseThrow(() -> new IllegalArgumentException("Factura no encontrada: " + command.numeroFactura()));
        facturaDomainService.emitir(factura);
        facturaRepository.save(factura);
        return factura;
    }

    @Override
    public Factura pagar(PagarFacturaCommand command) {
        Factura factura = facturaRepository.findByNumeroFactura(command.numeroFactura())
                .orElseThrow(() -> new IllegalArgumentException("Factura no encontrada: " + command.numeroFactura()));
        facturaDomainService.pagar(factura, command.fechaPago());
        facturaRepository.save(factura);
        return factura;
    }

    @Override
    public Factura anular(AnularFacturaCommand command) {
        Factura factura = facturaRepository.findByNumeroFactura(command.numeroFactura())
                .orElseThrow(() -> new IllegalArgumentException("Factura no encontrada: " + command.numeroFactura()));
        facturaDomainService.anular(factura);
        facturaRepository.save(factura);
        return factura;
    }

    @Override
    public Factura obtenerPorNumero(String numeroFactura) {
        return facturaRepository.findByNumeroFactura(numeroFactura)
                .orElseThrow(() -> new IllegalArgumentException("Factura no encontrada: " + numeroFactura));
    }

    @Override
    public List<Factura> listar() {
        return facturaRepository.findAll();
    }

    @Override
    public List<Factura> listarPorEstado(EstadoFactura estado) {
        return facturaRepository.findByEstado(estado);
    }
}
