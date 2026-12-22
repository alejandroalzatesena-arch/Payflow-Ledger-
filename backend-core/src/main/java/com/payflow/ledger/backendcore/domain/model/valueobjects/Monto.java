package com.payflow.ledger.backendcore.domain.model.valueobjects;

import java.math.BigDecimal;
import java.util.Objects;
import java.util.regex.Pattern;

public record Monto(BigDecimal cantidad, String moneda) {
    private static final Pattern MONEDA_PATTERN = Pattern.compile("^[A-Z]{3}$");

    public Monto {
        Objects.requireNonNull(cantidad, "cantidad no puede ser nula");
        Objects.requireNonNull(moneda, "moneda no puede ser nula");
        if (!MONEDA_PATTERN.matcher(moneda).matches()) {
            throw new IllegalArgumentException("Moneda inválida: " + moneda);
        }
    }

    public static Monto of(double cantidad, String moneda) {
        return new Monto(BigDecimal.valueOf(cantidad), moneda);
    }

    public Monto add(Monto otro) {
        if (!this.moneda.equals(otro.moneda)) {
            throw new IllegalArgumentException("No se pueden sumar monedas diferentes");
        }
        return new Monto(this.cantidad.add(otro.cantidad), this.moneda);
    }

    public Monto subtract(Monto otro) {
        if (!this.moneda.equals(otro.moneda)) {
            throw new IllegalArgumentException("No se pueden restar monedas diferentes");
        }
        return new Monto(this.cantidad.subtract(otro.cantidad), this.moneda);
    }

    public boolean isGreaterThan(Monto otro) {
        return this.cantidad.compareTo(otro.cantidad) > 0;
    }

    public boolean isGreaterOrEqual(Monto otro) {
        return this.cantidad.compareTo(otro.cantidad) >= 0;
    }
}
