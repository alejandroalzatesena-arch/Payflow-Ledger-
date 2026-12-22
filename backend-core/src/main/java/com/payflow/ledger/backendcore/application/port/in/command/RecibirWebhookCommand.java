package com.payflow.ledger.backendcore.application.port.in.command;

public record RecibirWebhookCommand(String webhookId, String evento, String payload,
                                    String firmaHmac, String idempotencyKey, String secret) {}
