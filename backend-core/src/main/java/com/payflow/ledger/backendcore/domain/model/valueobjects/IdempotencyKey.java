package com.payflow.ledger.backendcore.domain.model.valueobjects;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.regex.Pattern;

public record IdempotencyKey(String key, LocalDateTime creadoEn, LocalDateTime procesadoEn) {
    private static final Pattern KEY_PATTERN = Pattern.compile("^[A-Za-z0-9_-]{1,255}$");

    public IdempotencyKey {
        if (key == null || !KEY_PATTERN.matcher(key).matches()) {
            throw new IllegalArgumentException("Idempotency key inválida");
        }
        if (creadoEn == null) {
            creadoEn = LocalDateTime.now();
        }
        Objects.requireNonNull(procesadoEn, "procesadoEn no puede ser nulo");
    }
}
