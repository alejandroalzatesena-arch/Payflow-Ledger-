package com.payflow.ledger.backendcore;

import com.payflow.ledger.backendcore.application.port.in.command.CrearFacturaCommand;
import com.payflow.ledger.backendcore.application.service.impl.FacturaServiceImpl;
import com.payflow.ledger.backendcore.domain.model.Factura;
import com.payflow.ledger.backendcore.domain.model.enums.EstadoFactura;
import com.payflow.ledger.backendcore.domain.model.valueobjects.Monto;
import com.payflow.ledger.backendcore.domain.port.out.FacturaRepositoryPort;
import com.payflow.ledger.backendcore.domain.service.FacturaDomainService;
import com.payflow.ledger.backendcore.domain.service.LedgerDomainService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FacturaServiceTest {

    @Mock
    private FacturaRepositoryPort facturaRepository;
    @Mock
    private FacturaDomainService facturaDomainService;
    @Mock
    private LedgerDomainService ledgerDomainService;
    @InjectMocks
    private FacturaServiceImpl facturaService;

    @Test
    void crear_debeGuardarFacturaEnBorrador() {
        // given
        CrearFacturaCommand cmd = new CrearFacturaCommand("F-001", "CL-1", "Cliente A",
                1000.0, "USD", LocalDateTime.now().plusDays(30));
        Factura factura = Factura.builder()
                .numeroFactura("F-001").estado(EstadoFactura.BORRADOR)
                .monto(Monto.of(1000.0, "USD")).build();
        when(facturaDomainService.crear(anyString(), anyString(), anyString(), any(), anyString(), any()))
                .thenReturn(factura);

        // when
        Factura resultado = facturaService.crear(cmd);

        // then
        assertThat(resultado.getNumeroFactura()).isEqualTo("F-001");
        assertThat(resultado.getEstado()).isEqualTo(EstadoFactura.BORRADOR);
        verify(facturaRepository).save(factura);
    }

    @Test
    void listarPorEstado_debeRetornarFacturasFiltradas() {
        // given
        Factura f1 = Factura.builder().numeroFactura("F-1").estado(EstadoFactura.PAGADA).build();
        Factura f2 = Factura.builder().numeroFactura("F-2").estado(EstadoFactura.PAGADA).build();
        when(facturaRepository.findByEstado(EstadoFactura.PAGADA)).thenReturn(List.of(f1, f2));

        // when
        List<Factura> resultado = facturaService.listarPorEstado(EstadoFactura.PAGADA);

        // then
        assertThat(resultado).hasSize(2);
        assertThat(resultado).allMatch(f -> f.getEstado() == EstadoFactura.PAGADA);
    }

    @Test
    void obtenerPorNumero_noExistente_debeLanzarExcepcion() {
        // given
        when(facturaRepository.findByNumeroFactura("NO-EXISTE")).thenReturn(Optional.empty());

        // when / then
        assertThat(org.assertj.core.api.Assertions.assertThatThrownBy(
                () -> facturaService.obtenerPorNumero("NO-EXISTE")))
        .isInstanceOf(IllegalArgumentException.class);
    }
}
