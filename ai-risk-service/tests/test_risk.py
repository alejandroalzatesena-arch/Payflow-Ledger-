import pytest
from fastapi.testclient import TestClient

from app.main import app

client = TestClient(app)
SERVICE_KEY = "dev-service-key-change-me"
HEADERS = {"X-Service-Key": SERVICE_KEY}


def test_health():
    r = client.get("/health")
    assert r.status_code == 200
    assert r.json()["status"] == "ok"


def test_analyze_sin_service_key():
    r = client.post("/api/v1/risk/analyze", json={
        "transaction_id": "t1", "monto": 100, "cliente_id": "c1", "timestamp": "2026-01-01T00:00:00Z"
    })
    assert r.status_code == 401


def test_analyze_monto_inusual():
    r = client.post("/api/v1/risk/analyze", json={
        "transaction_id": "t2", "monto": 50000, "cliente_id": "c2", "timestamp": "2026-01-01T00:00:00Z"
    }, headers=HEADERS)
    assert r.status_code == 200
    body = r.json()
    assert body["es_atipica"] is True
    assert body["score"] > 0
    assert "monto" in " ".join(body["motivos"]).lower()


def test_analyze_monto_normal():
    r = client.post("/api/v1/risk/analyze", json={
        "transaction_id": "t3", "monto": 50, "cliente_id": "c3", "timestamp": "2026-01-01T00:00:00Z"
    }, headers=HEADERS)
    assert r.status_code == 200
    body = r.json()
    assert body["es_atipica"] is False


def test_summary():
    r = client.post("/api/v1/summary", headers=HEADERS)
    assert r.status_code == 200
    assert "resumen" in r.json()
