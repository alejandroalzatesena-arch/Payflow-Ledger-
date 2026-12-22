package com.payflow.ledger.backendcore.application.service.impl;

import com.payflow.ledger.backendcore.application.port.in.command.AbonarCommand;
import com.payflow.ledger.backendcore.application.port.in.command.CargarCommand;
import com.payflow.ledger.backendcore.domain.model.Cuenta;
import com.payflow.ledger.backendcore.domain.model.MovimientoLedger;
import com.payflow.ledger.backendcore.domain.port.in.CuentaUseCase;
import com.payflow.ledger.backendcore.domain.port.out.CuentaRepositoryPort;
import com.payflow.ledger.backendcore.domain.port.out.MovimientoLedgerRepositoryPort;
import com.payflow.ledger.backendcore.domain.service.CuentaDomainService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class CuentaServiceImpl implements CuentaUseCase {

    private final CuentaRepositoryPort cuentaRepository;
    private final MovimientoLedgerRepositoryPort movimientoRepository;
    private final CuentaDomainService cuentaDomainService;

    @Override
    public Cuenta abonar(AbonarCommand command) {
        Cuenta cuenta = cuentaRepository.findByNumeroCuenta(command.numeroCuenta())
                .orElseThrow(() -> new IllegalArgumentException("Cuenta no encontrada: " + command.numeroCuenta()));
        MovimientoLedger movimiento = cuentaDomainService.abonar(cuenta, command.monto(), command.descripcion(), command.referenciaExterna());
        cuentaRepository.save(cuenta);
        movimientoRepository.save(movimiento);
        return cuenta;
    }

    @Override
    public Cuenta cargar(CargarCommand command) {
        Cuenta cuenta = cuentaRepository.findByNumeroCuenta(command.numeroCuenta())
                .orElseThrow(() -> new IllegalArgumentException("Cuenta no encontrada: " + command.numeroCuenta()));
        MovimientoLedger movimiento = cuentaDomainService.cargar(cuenta, command.monto(), command.descripcion(), command.referenciaExterna());
        cuentaRepository.save(cuenta);
        movimientoRepository.save(movimiento);
        return cuenta;
    }

    @Override
    public com.payflow.ledger.backendcore.domain.model.valueobjects.Monto consultarSaldo(String numeroCuenta) {
        Cuenta cuenta = cuentaRepository.findByNumeroCuenta(numeroCuenta)
                .orElseThrow(() -> new IllegalArgumentException("Cuenta no encontrada: " + numeroCuenta));
        return cuenta.getSaldoDisponible();
    }

    @Override
    public List<MovimientoLedger> listarMovimientos(String numeroCuenta) {
        Cuenta cuenta = cuentaRepository.findByNumeroCuenta(numeroCuenta)
                .orElseThrow(() -> new IllegalArgumentException("Cuenta no encontrada: " + numeroCuenta));
        return movimientoRepository.findByCuentaIdOrderByFechaOperacionDesc(cuenta.getId());
    }
}
