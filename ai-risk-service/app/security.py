"""Seguridad por cabecera X-Service-Key."""
from fastapi import HTTPException, Header


def verificar_service_key(x_service_key: str | None, expected: str) -> None:
    if not x_service_key or x_service_key != expected:
        raise HTTPException(status_code=401, detail="Unauthorized: X-Service-Key inválida")
