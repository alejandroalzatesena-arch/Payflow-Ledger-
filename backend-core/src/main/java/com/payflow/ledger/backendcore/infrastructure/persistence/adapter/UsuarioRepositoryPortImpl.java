package com.payflow.ledger.backendcore.infrastructure.persistence.adapter;

import com.payflow.ledger.backendcore.domain.model.Usuario;
import com.payflow.ledger.backendcore.domain.port.out.UsuarioRepositoryPort;
import com.payflow.ledger.backendcore.infrastructure.persistence.repository.jpa.UsuarioJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class UsuarioRepositoryPortImpl implements UsuarioRepositoryPort {

    private final UsuarioJpaRepository repository;

    @Override
    public Optional<Usuario> findByUsername(String username) {
        return repository.findByUsername(username).map(this::toDomain);
    }

    @Override
    public void save(Usuario usuario) {
        repository.save(toJpa(usuario));
    }

    private Usuario toDomain(com.payflow.ledger.backendcore.infrastructure.persistence.entity.UsuarioJpaEntity e) {
        return Usuario.builder().id(e.getId()).username(e.getUsername()).password(e.getPassword())
                .rol(e.getRol()).enabled(e.getEnabled()).build();
    }

    private com.payflow.ledger.backendcore.infrastructure.persistence.entity.UsuarioJpaEntity toJpa(Usuario u) {
        return com.payflow.ledger.backendcore.infrastructure.persistence.entity.UsuarioJpaEntity.builder()
                .id(u.getId()).username(u.getUsername()).password(u.getPassword()).rol(u.getRol()).enabled(u.getEnabled()).build();
    }
}
