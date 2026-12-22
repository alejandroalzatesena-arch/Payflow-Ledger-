package com.payflow.ledger.backendcore.domain.port.in;

import com.payflow.ledger.backendcore.application.port.in.command.RecibirWebhookCommand;
import com.payflow.ledger.backendcore.domain.model.WebhookEntregado;

import java.util.List;

public interface WebhookUseCase {
    WebhookEntregado recibir(RecibirWebhookCommand command);
    void reintentar(String webhookId);
    List<WebhookEntregado> listar();
}
