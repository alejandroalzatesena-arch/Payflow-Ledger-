# PayFlow Ledger

Portafolio de gestión de facturación, saldos y webhooks B2B. Backend en **Java 21 + Spring Boot 3 (última estable)** con **Arquitectura Hexagonal**, frontend **Angular 22+ standalone + Tailwind CSS**, microservicio de riesgo **FastAPI Python 3.12**, todo orquestado con **Docker Compose**.

---

## 1. Arquitectura

### Backend — Puertos y Adaptadores (Hexagonal)

```mermaid
graph TD
    subgraph UI [Interfaz / Cliente]
      REST[REST Controller]
    end

    subgraph App [Application — Casos de uso]
      CU[CuentaUseCase]
      FU[FacturaUseCase]
      WU[WebhookUseCase]
      AU[AuthUseCase]
    end

    subgraph Domain [Domain — reglas puras]
      CS[CuentaDomainService]
      LS[LedgerDomainService — doble entrada]
      FS[FacturaDomainService]
      WS[WebhookDomainService]
      VO[Value Objects: Monto, IdempotencyKey]
    end

    subgraph Infra [Infrastructure — adaptadores]
      JPA[JPA / Flyway / PostgreSQL]
      REDIS[(Redis)]
      SEC[JWT Security]
      WEB[Webhook HMAC + Idempotency]
    end

    REST --> CU & FU & WU & AU
    CU --> CS
    FU --> FS & LS
    WU --> WS & WEB
    AU --> SEC
    CS --> JPA
    LS --> JPA
    FS --> JPA
    WS --> JPA & REDIS
    JPA <--> PostgreSQL[(PostgreSQL)]
```

### Flujo de idempotencia de webhooks

```mermaid
sequenceDiagram
    participant C as Cliente / Proveedor
    participant WC as Webhook Controller
    participant WS as Webhook Service
    participant IR as Idempotency Repository (PostgreSQL UNIQUE key)
    participant BS as Business Service (Factura/Ledger)

    C->>WC: POST /webhooks (Idempotency-Key, X-Signature, payload)
    WC->>WS: recibir(command)
    WS->>IR: existsByKey(idempotencyKey)?
    alt ya procesada
      IR-->>WS: Duplicado -> ignorar, devolver webhook existente
    else primera vez
      WS->>WS: validar HMAC-SHA256
      WS->>IR: persistir clave idempotente (UNIQUE)
      WS->>BS: procesar evento (pagar factura / ledger doble entrada)
      BS-->>WS: resultado
      WS->>WC: Webhook entregado
    end
```

---

## 2. Estructura del monorepo

```
payflow-ledger/
├── backend-core/              # Spring Boot 3, Java 21, PostgreSQL, Flyway
│   ├── src/main/java/com/payflow/ledger/backendcore/
│   │   ├── domain/            # modelo, servicios de dominio, puertos (in/out)
│   │   ├── application/       # casos de uso, comandos, servicios aplicación
│   │   └── infrastructure/    # adaptadores REST, JPA, seguridad JWT, excepciones, config
│   └── src/main/resources/
│       ├── application.yml
│       └── db/migration/      # Flyway V1__schema.sql, V2__seed.sql
│   └── src/test/              # pruebas unitarias e integración
├── frontend/                  # Angular 22 standalone, TypeScript, Tailwind CSS
│   ├── src/app/
│   │   ├── core/              # modelos, servicios, guard, interceptor JWT
│   │   ├── features/          # dashboard, facturas, webhooks, login
│   │   └── layout/            # layout principal
│   └── package.json, tailwind.config.js
├── ai-risk-service/           # FastAPI, Python 3.12
│   ├── app/main.py, security.py, risk_engine.py
│   ├── requirements.txt, Dockerfile
│   └── tests/test_risk.py     # pytest
├── infra/                     # docker-compose.yml
├── .github/workflows/ci.yml   # GitHub Actions CI
└── README.md
```

---

## 3. Requisitos

- Docker + Docker Compose
- (Opcional para desarrollo local) Java 21, Node 22, Python 3.12, Maven/Gradle

---

## 4. Ejecución con Docker Compose

Desde la raíz del proyecto:

```bash
# 1. Copiar variables de entorno
cp backend-core/.env.example backend-core/.env
cp ai-risk-service/.env.example ai-risk-service/.env
cp frontend/.env.example frontend/.env

# 2. Ajustar secretos en .env (JWT_SECRET, AI_SERVICE_KEY, LLM_API_KEY si se usa LLM)

# 3. Levantar toda la pila
docker compose -f infra/docker-compose.yml up -d --build

# 4. Verificar healthchecks
docker compose -f infra/docker-compose.yml ps
```

Servicios expuestos:

| Servicio | Puerto | Descripción |
|---|---|---|
| backend-core | 8080 | API REST + Swagger en `/swagger-ui.html` |
| ai-risk-service | 8001 | Análisis de riesgo y resumen ejecutivo |
| frontend | 4200 | Angular (portafolio) |
| postgres | 5432 | Base de datos del ledger |
| redis | 6379 | Caché / colas auxiliares |

Todos los contenedores corren con **usuario no-root** y tienen **healthchecks**.

---

## 5. Endpoints principales (backend)

```
POST   /api/v1/auth/login               # JWT access + refresh
POST   /api/v1/auth/refresh             # Renovar access token

GET    /api/v1/cuentas/{numero}/saldo
POST   /api/v1/cuentas/{numero}/abonar  # ledger doble entrada
POST   /api/v1/cuentas/{numero}/cargar
GET    /api/v1/cuentas/{numero}/movimientos

POST   /api/v1/facturas                 # crear (BORRADOR)
POST   /api/v1/facturas/{nro}/emitir
POST   /api/v1/facturas/{nro}/pagar
POST   /api/v1/facturas/{nro}/anular
GET    /api/v1/facturas/{nro}
GET    /api/v1/facturas?estado=EMITIDA

POST   /api/v1/webhooks                 # Idempotency-Key + X-Signature HMAC-SHA256
GET    /api/v1/webhooks                 # entregas, reintentos, errores
```

RBAC: `ADMIN`, `ANALISTA`, `CLIENTE`. CORS estricto. Manejo global de errores.

---

## 6. Endpoints ai-risk-service

```
POST   /api/v1/risk/analyze   # X-Service-Key, clasifica transacción atípica (reglas / LLM)
POST   /api/v1/summary        # X-Service-Key, resumen ejecutivo en español
GET    /health
```

Modo fallback: si no hay `LLM_API_KEY`, usa reglas deterministas (monto inusual > 10,000). Las claves nunca se escriben en logs.

---

## 7. Pruebas

### Backend (Maven)
```bash
cd backend-core
./mvnw -B test
```
Cubre: idempotencia de webhooks, concurrencia de saldos (doble entrada), RBAC, servicios de cuenta y factura.

### AI Risk (pytest)
```bash
cd ai-risk-service
pip install -r requirements.txt
pytest -q
```

### CI (GitHub Actions)
`.github/workflows/ci.yml` ejecuta pruebas de backend, ai-risk y build de frontend en cada push/PR.

---

## 8. Notas de producción

- Ledger de doble entrada: los saldos nunca se sobrescriben; cada abono/cargo crea un `MovimientoLedger` con `saldo_anterior` y `saldo_nuevo`.
- Idempotency-Key persistida con `UNIQUE` en PostgreSQL para evitar cobros duplicados.
- Webhooks validan firma HMAC-SHA256.
- JWT + refresh token con expiración configurable; contraseñas hasheadas con BCrypt.
- Imágenes Docker con usuario no-root y healthchecks para orquestadores.
