package com.payflow.ledger.backendcore;

import com.payflow.ledger.backendcore.domain.model.Usuario;
import com.payflow.ledger.backendcore.domain.port.out.UsuarioRepositoryPort;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@TestPropertySource(locations = "classpath:application-test.yml")
class RbacSecurityTest {

    @Autowired
    private UsuarioRepositoryPort usuarioRepository;

    @Test
    void rolesRBAC_debenExistir() {
        // Seed V2 carga admin, analista, cliente
        Usuario admin = usuarioRepository.findByUsername("admin").orElseThrow();
        Usuario analista = usuarioRepository.findByUsername("analista").orElseThrow();
        Usuario cliente = usuarioRepository.findByUsername("cliente").orElseThrow();

        assertThat(admin.getRol()).isEqualTo("ADMIN");
        assertThat(analista.getRol()).isEqualTo("ANALISTA");
        assertThat(cliente.getRol()).isEqualTo("CLIENTE");
        assertThat(admin.getEnabled()).isTrue();
    }
}
