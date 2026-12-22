package com.payflow.ledger.backendcore.infrastructure.web.exception;

public class BusinessException extends RuntimeException {
    public BusinessException(String message) {
        super(message);
    }
}
