package com.payflow.ledger.backendcore.domain.port.in;

import com.payflow.ledger.backendcore.domain.model.Usuario;

public interface AuthUseCase {
    String login(String username, String password);
    String refresh(String refreshToken);
    Usuario obtenerUsuario(String username);
}
