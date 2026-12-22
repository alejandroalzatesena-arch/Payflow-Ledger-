package com.payflow.ledger.backendcore.infrastructure.web;

import com.payflow.ledger.backendcore.application.port.in.command.AnularFacturaCommand;
import com.payflow.ledger.backendcore.application.port.in.command.CrearFacturaCommand;
import com.payflow.ledger.backendcore.application.port.in.command.EmitirFacturaCommand;
import com.payflow.ledger.backendcore.application.port.in.command.PagarFacturaCommand;
import com.payflow.ledger.backendcore.application.service.impl.FacturaServiceImpl;
import com.payflow.ledger.backendcore.domain.model.Factura;
import com.payflow.ledger.backendcore.domain.model.enums.EstadoFactura;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/facturas")
@RequiredArgsConstructor
@Tag(name = "Facturas", description = "Facturación y estados de cobro")
public class FacturaController {

    private final FacturaServiceImpl facturaService;

    @PostMapping
    @Operation(summary = "Crear factura en borrador")
    public ResponseEntity<Factura> crear(@RequestBody CrearFacturaRequest request) {
        Factura f = facturaService.crear(new CrearFacturaCommand(request.numeroFactura(), request.clienteId(),
                request.clienteNombre(), request.monto(), request.moneda(), request.fechaVencimiento()));
        return ResponseEntity.ok(f);
    }

    @PostMapping("/{numeroFactura}/emitir")
    @Operation(summary = "Emitir factura")
    public ResponseEntity<Factura> emitir(@PathVariable String numeroFactura,
                                          @RequestBody EmitirFacturaRequest request) {
        Factura f = facturaService.emitir(new EmitirFacturaCommand(numeroFactura, request.fechaEmision()));
        return ResponseEntity.ok(f);
    }

    @PostMapping("/{numeroFactura}/pagar")
    @Operation(summary = "Pagar factura")
    public ResponseEntity<Factura> pagar(@PathVariable String numeroFactura,
                                         @RequestBody PagarFacturaRequest request) {
        Factura f = facturaService.pagar(new PagarFacturaCommand(numeroFactura, request.fechaPago()));
        return ResponseEntity.ok(f);
    }

    @PostMapping("/{numeroFactura}/anular")
    @Operation(summary = "Anular factura")
    public ResponseEntity<Factura> anular(@PathVariable String numeroFactura) {
        Factura f = facturaService.anular(new AnularFacturaCommand(numeroFactura));
        return ResponseEntity.ok(f);
    }

    @GetMapping("/{numeroFactura}")
    @Operation(summary = "Obtener factura por número")
    public ResponseEntity<Factura> obtener(@PathVariable String numeroFactura) {
        return ResponseEntity.ok(facturaService.obtenerPorNumero(numeroFactura));
    }

    @GetMapping
    @Operation(summary = "Listar facturas (opcional filtro por estado)")
    public ResponseEntity<List<Factura>> listar(@RequestParam(required = false) EstadoFactura estado) {
        List<Factura> facturas = estado != null ? facturaService.listarPorEstado(estado) : facturaService.listar();
        return ResponseEntity.ok(facturas);
    }

    public record CrearFacturaRequest(String numeroFactura, String clienteId, String clienteNombre,
                                      double monto, String moneda, java.time.LocalDateTime fechaVencimiento) {}
    public record EmitirFacturaRequest(java.time.LocalDateTime fechaEmision) {}
    public record PagarFacturaRequest(java.time.LocalDateTime fechaPago) {}
}
