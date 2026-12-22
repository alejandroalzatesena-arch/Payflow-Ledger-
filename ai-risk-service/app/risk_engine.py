"""Motor de riesgo desacoplado: fallback determinista basado en reglas."""
from __future__ import annotations

from .main import Transaccion, Analisis

UMBRAL_MONTO_INUSUAL = 10_000.0


def analizar_reglas(req: Transaccion) -> Analisis:
    motivos: list[str] = []
    score = 0.0

    if req.monto > UMBRAL_MONTO_INUSUAL:
        motivos.append("monto inusual por encima del umbral")
        score += 0.6

    # Simulación de frecuencia alta (sin acceso a BD: placeholder extensible)
    if req.monto > 50_000:
        motivos.append("monto crítico")
        score += 0.3

    es_atipica = score >= 0.5
    recomendacion = "revisar manualmente" if es_atipica else "aprobar automáticamente"

    return Analisis(
        transaction_id=req.transaction_id,
        es_atipica=es_atipica,
        score=round(score, 2),
        motivos=motivos,
        recomendacion=recomendacion,
    )


def resumen_ejecutivo() -> str:
    return (
        "Resumen ejecutivo de riesgo (español): las transacciones se clasifican mediante reglas "
        "deterministas cuando no hay proveedor LLM configurado. No se exponen datos sensibles de clientes "
        "ni claves de API en los registros de ejecución."
    )
