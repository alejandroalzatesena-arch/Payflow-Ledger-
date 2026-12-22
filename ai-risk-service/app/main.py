"""AI Risk Service - PayFlow Ledger.

Endpoints protegidos por X-Service-Key. Modo fallback determinista basado en reglas
cuando no hay LLM_API_KEY configurada. Nunca expone API keys ni datos sensibles en logs.
"""
import os
import logging
from fastapi import FastAPI, Header, HTTPException
from pydantic import BaseModel

from .risk_engine import analizar_reglas, resumen_ejecutivo
from .security import verificar_service_key

app = FastAPI(title="AI Risk Service", version="1.0.0")

SERVICE_KEY = os.getenv("SERVICE_KEY", "dev-service-key-change-me")
LLM_API_KEY = os.getenv("LLM_API_KEY")
LLM_MODEL = os.getenv("LLM_MODEL", "gpt-4o-mini")
LLM_BASE_URL = os.getenv("LLM_BASE_URL", "https://api.openai.com/v1")

logger = logging.getLogger("risk")
logging.basicConfig(level=logging.INFO, format="%(asctime)s %(levelname)s %(message)s")

# Sanitizer: nunca loguear secrets
class SecretFilter(logging.Filter):
    def filter(self, record: logging.LogRecord) -> bool:
        msg = record.getMessage()
        for s in [SERVICE_KEY, LLM_API_KEY or ""]:
            if s and s in msg:
                record.msg = record.msg.replace(s, "***")
        return True

logger.addFilter(SecretFilter())


class Transaccion(BaseModel):
    transaction_id: str
    monto: float
    moneda: str = "USD"
    cliente_id: str
    timestamp: str


class Analisis(BaseModel):
    transaction_id: str
    es_atipica: bool
    score: float
    motivos: list[str]
    recomendacion: str


@app.get("/health")
def health():
    return {"status": "ok", "service": "ai-risk-service", "llm_configured": bool(LLM_API_KEY)}


@app.post("/api/v1/risk/analyze", response_model=Analisis)
def analyze(req: Transaccion, x_service_key: str = Header(None)):
    verificar_service_key(x_service_key, SERVICE_KEY)
    logger.info("analyze inicio tx=%s monto=%s", req.transaction_id, req.monto)

    if LLM_API_KEY:
        # Placeholder de integración LLM desacoplada (no se expone la key en logs)
        try:
            return _analisis_llm(req)
        except Exception as exc:  # noqa: BLE001
            logger.warning("LLM falló, usando fallback: %s", exc)

    # Fallback determinista basado en reglas
    return analizar_reglas(req)


@app.post("/api/v1/summary")
def summary(x_service_key: str = Header(None)):
    verificar_service_key(x_service_key, SERVICE_KEY)
    logger.info("summary solicitado")
    return {"resumen": resumen_ejecutivo()}


def _analisis_llm(req: Transaccion) -> Analisis:
    """Integra con LLM vía LLM_BASE_URL / LLM_MODEL. La clave viaja solo en header Authorization."""
    import httpx  # type: ignore
    headers = {"Authorization": f"Bearer {LLM_API_KEY}", "Content-Type": "application/json"}
    payload = {
        "model": LLM_MODEL,
        "messages": [
            {"role": "system", "content": "Eres un analista de riesgo financiero. Responde solo JSON."},
            {"role": "user", "content": f"Analiza transacción: {req.model_dump()}"},
        ],
    }
    with httpx.Client(timeout=10) as client:
        r = client.post(f"{LLM_BASE_URL.rstrip('/')}/chat/completions", headers=headers, json=payload)
        r.raise_for_status()
        data = r.json()
    contenido = data.get("choices", [{}])[0].get("message", {}).get("content", "{}")
    import json as _json
    try:
        parsed = _json.loads(contenido)
    except _json.JSONDecodeError:
        parsed = analizar_reglas(req).model_dump()
    return Analisis(transaction_id=req.transaction_id, **parsed)
