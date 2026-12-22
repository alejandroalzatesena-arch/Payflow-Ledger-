package com.payflow.ledger.backendcore.domain.port.out;

import com.payflow.ledger.backendcore.domain.model.Usuario;

import java.util.Optional;

public interface UsuarioRepositoryPort {
    Optional<Usuario> findByUsername(String username);
    void save(Usuario usuario);
}
