package com.payflow.ledger.backendcore;

import com.payflow.ledger.backendcore.application.port.in.command.AbonarCommand;
import com.payflow.ledger.backendcore.application.service.impl.CuentaServiceImpl;
import com.payflow.ledger.backendcore.domain.model.Cuenta;
import com.payflow.ledger.backendcore.domain.model.valueobjects.Monto;
import com.payflow.ledger.backendcore.domain.port.out.CuentaRepositoryPort;
import com.payflow.ledger.backendcore.domain.port.out.MovimientoLedgerRepositoryPort;
import com.payflow.ledger.backendcore.domain.service.CuentaDomainService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@TestPropertySource(locations = "classpath:application-test.yml")
class SaldoConcurrenciaTest {

    @Autowired
    private CuentaServiceImpl cuentaService;
    @Autowired
    private CuentaRepositoryPort cuentaRepository;

    @Test
    void abonosConcurrentes_noPierdenSaldo() throws InterruptedException {
        // given
        Cuenta cuenta = Cuenta.builder()
                .numeroCuenta("CC-1").titular("Concurrente")
                .saldoDisponible(Monto.of(0.0, "USD")).build();
        cuentaRepository.save(cuenta);

        int hilos = 20;
        int abonosPorHilo = 50;
        double montoPorAbono = 10.0;
        int totalEsperado = hilos * abonosPorHilo;

        ExecutorService executor = Executors.newFixedThreadPool(hilos);
        CountDownLatch latch = new CountDownLatch(hilos);
        AtomicInteger errores = new AtomicInteger(0);

        for (int h = 0; h < hilos; h++) {
            executor.submit(() -> {
                try {
                    for (int i = 0; i < abonosPorHilo; i++) {
                        try {
                            cuentaService.abonar(new AbonarCommand("CC-1", montoPorAbono, "conc", "ref-" + h + "-" + i));
                        } catch (Exception e) {
                            errores.incrementAndGet();
                        }
                    }
                } finally {
                    latch.countDown();
                }
            });
        }

        latch.await(60, TimeUnit.SECONDS);
        executor.shutdown();
        executor.awaitTermination(60, TimeUnit.SECONDS);

        // then
        assertThat(errores.get()).isZero();
        Monto saldoFinal = cuentaService.consultarSaldo("CC-1");
        assertThat(saldoFinal.cantidad()).isEqualTo(totalEsperado * montoPorAbono);
    }
}
