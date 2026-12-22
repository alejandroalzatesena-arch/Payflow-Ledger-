package com.payflow.ledger.backendcore.infrastructure.web;

import com.payflow.ledger.backendcore.application.port.in.command.AbonarCommand;
import com.payflow.ledger.backendcore.application.port.in.command.CargarCommand;
import com.payflow.ledger.backendcore.application.service.impl.CuentaServiceImpl;
import com.payflow.ledger.backendcore.domain.model.Cuenta;
import com.payflow.ledger.backendcore.domain.model.MovimientoLedger;
import com.payflow.ledger.backendcore.domain.model.valueobjects.Monto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/cuentas")
@RequiredArgsConstructor
@Tag(name = "Cuentas", description = "Gestión de cuentas y movimientos del ledger")
public class CuentaController {

    private final CuentaServiceImpl cuentaService;

    @PostMapping("/{numeroCuenta}/abonar")
    @Operation(summary = "Abonar monto a cuenta (ledger)")
    public ResponseEntity<Cuenta> abonar(@PathVariable String numeroCuenta,
                                         @RequestBody AbonoRequest request) {
        Cuenta cuenta = cuentaService.abonar(new AbonarCommand(numeroCuenta, request.monto(),
                request.descripcion(), request.referenciaExterna()));
        return ResponseEntity.ok(cuenta);
    }

    @PostMapping("/{numeroCuenta}/cargar")
    @Operation(summary = "Cargo a cuenta (ledger)")
    public ResponseEntity<Cuenta> cargar(@PathVariable String numeroCuenta,
                                         @RequestBody CargoRequest request) {
        Cuenta cuenta = cuentaService.cargar(new CargarCommand(numeroCuenta, request.monto(),
                request.descripcion(), request.referenciaExterna()));
        return ResponseEntity.ok(cuenta);
    }

    @GetMapping("/{numeroCuenta}/saldo")
    @Operation(summary = "Consultar saldo disponible")
    public ResponseEntity<Monto> saldo(@PathVariable String numeroCuenta) {
        return ResponseEntity.ok(cuentaService.consultarSaldo(numeroCuenta));
    }

    @GetMapping("/{numeroCuenta}/movimientos")
    @Operation(summary = "Listar movimientos de cuenta")
    public ResponseEntity<List<MovimientoLedger>> movimientos(@PathVariable String numeroCuenta) {
        return ResponseEntity.ok(cuentaService.listarMovimientos(numeroCuenta));
    }

    public record AbonoRequest(double monto, String descripcion, String referenciaExterna) {}
    public record CargoRequest(double monto, String descripcion, String referenciaExterna) {}
}
