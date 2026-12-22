package com.payflow.ledger.backendcore;

import com.payflow.ledger.backendcore.application.port.in.command.AbonarCommand;
import com.payflow.ledger.backendcore.application.port.in.command.CargarCommand;
import com.payflow.ledger.backendcore.application.service.impl.CuentaServiceImpl;
import com.payflow.ledger.backendcore.domain.model.Cuenta;
import com.payflow.ledger.backendcore.domain.model.MovimientoLedger;
import com.payflow.ledger.backendcore.domain.model.enums.TipoMovimiento;
import com.payflow.ledger.backendcore.domain.model.valueobjects.Monto;
import com.payflow.ledger.backendcore.domain.port.out.CuentaRepositoryPort;
import com.payflow.ledger.backendcore.domain.port.out.MovimientoLedgerRepositoryPort;
import com.payflow.ledger.backendcore.domain.service.CuentaDomainService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CuentaServiceTest {

    @Mock
    private CuentaRepositoryPort cuentaRepository;
    @Mock
    private MovimientoLedgerRepositoryPort movimientoRepository;
    @Mock
    private CuentaDomainService cuentaDomainService;
    @InjectMocks
    private CuentaServiceImpl cuentaService;

    @Test
    void abonar_debeGuardarCuentaYMovimiento() {
        // given
        Cuenta cuenta = Cuenta.builder()
                .id(1L).numeroCuenta("C-001").titular("Cliente Test")
                .saldoDisponible(Monto.of(100.0, "USD")).build();
        AbonarCommand cmd = new AbonarCommand("C-001", 50.0, "Abono test", "REF-1");
        MovimientoLedger movimiento = MovimientoLedger.builder()
                .tipo(TipoMovimiento.ABONO).monto(Monto.of(50.0, "USD")).build();

        when(cuentaRepository.findByNumeroCuenta("C-001")).thenReturn(Optional.of(cuenta));
        when(cuentaDomainService.abonar(any(Cuenta.class), any(), anyString(), anyString()))
                .thenReturn(movimiento);

        // when
        Cuenta resultado = cuentaService.abonar(cmd);

        // then
        assertThat(resultado).isEqualTo(cuenta);
        verify(cuentaRepository).save(cuenta);
        verify(movimientoRepository).save(movimiento);
    }

    @Test
    void consultarSaldo_debeRetornarMontoDeCuenta() {
        // given
        Cuenta cuenta = Cuenta.builder()
                .numeroCuenta("C-002").saldoDisponible(Monto.of(250.0, "USD")).build();
        when(cuentaRepository.findByNumeroCuenta("C-002")).thenReturn(Optional.of(cuenta));

        // when
        Monto saldo = cuentaService.consultarSaldo("C-002");

        // then
        assertThat(saldo.cantidad()).isEqualTo(250.0);
        assertThat(saldo.moneda()).isEqualTo("USD");
    }

    @Test
    void abonar_cuentaNoExistente_debeLanzarExcepcion() {
        // given
        when(cuentaRepository.findByNumeroCuenta("INEXISTENTE")).thenReturn(Optional.empty());

        // when / then
        assertThat(org.assertj.core.api.Assertions.assertThatThrownBy(
                () -> cuentaService.abonar(new AbonarCommand("INEXISTENTE", 10, "x", "y")))
        ).isInstanceOf(IllegalArgumentException.class);
    }
}
