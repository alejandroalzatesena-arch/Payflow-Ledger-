# PayFlow Ledger

> Portafolio de gestión de facturación, saldos y webhooks B2B — Arquitectura Hexagonal (Ports & Adapters) + Docker Compose + Angular 22 + Spring Boot 3 + FastAPI

[![Java 21](https://img.shields.io/badge/Java-21-ed8b00?logo=java&logoColor=white)](https://adoptium.net/)
[![Spring Boot 3](https://img.shields.io/badge/Spring%20Boot-3.4-6DB33F?logo=spring-boot&logoColor=white)](https://spring.io/projects/spring-boot)
[![Angular 22](https://img.shields.io/badge/Angular-22-DD0031?logo=angular&logoColor=white)](https://angular.io/)
[![Tailwind CSS](https://img.shields.io/badge/Tailwind-3-06B6D4?logo=tailwindcss&logoColor=white)](https://tailwindcss.com/)
[![FastAPI](https://img.shields.io/badge/FastAPI-0.115-009688?logo=fastapi&logoColor=white)](https://fastapi.tiangolo.com/)
[![PostgreSQL](https://img.shields.io/badge/PostgreSQL-16-336791?logo=postgresql&logoColor=white)](https://www.postgresql.org/)
[![Redis](https://img.shields.io/badge/Redis-7-DC382D?logo=redis&logoColor=white)](https://redis.io/)
[![Docker Compose](https://img.shields.io/badge/Docker%20Compose-Ready-2496ED?logo=docker&logoColor=white)](https://docs.docker.com/compose/)
[![License: MIT](https://img.shields.io/badge/License-MIT-green.svg)](LICENSE)

---

## 📋 Tabla de contenidos

1. [Descripción del proyecto](#descripción-del-proyecto)
2. [Arquitectura del sistema](#arquitectura-del-sistema)
3. [Estructura del monorepo](#estructura-del-monorepo)
4. [Módulos del sistema](#módulos-del-sistema)
5. [Requisitos previos](#requisitos-previos)
6. [Instalación y ejecución rápida](#instalación-y-ejecución-rápida)
7. [Ejecución en desarrollo (sin Docker)](#ejecución-en-desarrollo-sin-docker)
8. [Endpoints de la API](#endpoints-de-la-api)
9. [Flujo de idempotencia y doble entrada contable](#flujo-de-idempotencia-y-doble-entrada-contable)
10. [Seguridad y autenticación](#seguridad-y-autenticación)
11. [Pruebas](#pruebas)
12. [Integración continua (CI/CD)](#integración-continua-cicd)
13. [Variables de entorno](#variables-de-entorno)
14. [Contribución](#contribución)
15. [Licencia](#licencia)
16. [Contacto](#contacto)

---

## 1. Descripción del proyecto

**PayFlow Ledger** es un sistema B2B completo para la gestión de facturación, saldos contables y webhooks entrantes. Está diseñado bajo los principios de **Arquitectura Hexagonal (Ports & Adapters)** para garantizar la separación de responsabilidades, testabilidad e independencia de frameworks.

### Funcionalidades principales

| Módulo | Características |
|--------|----------------|
| **Dashboard financiero** | Saldo disponible, movimientos recientes, gráficas simples de ingresos/egresos, exportación CSV |
| **Facturación / cobros** | Estados BORRADOR, EMITIDA, PAGADA, VENCIDA con vista de detalle |
| **Panel de webhooks** | Visualización de entregas, reintentos y errores de webhooks |
| **Autenticación** | JWT + refresh token, AuthGuard, interceptor HTTP, RBAC (ADMIN, ANALISTA, CLIENTE) |
| **Ledger contable** | Doble entrada: abonos y cargos sin sobrescribir saldos directamente |
| **Webhooks entrantes** | Firma HMAC-SHA256, Idempotency-Key persistida en PostgreSQL (UNIQUE) |
| **Servicio de riesgo** | Análisis de transacciones atípicas con fallback determinista si no hay LLM |

---

## 2. Arquitectura del sistema

### 2.1 Arquitectura Hexagonal (backend-core)

El backend está dividido en tres capas estrictas:

```mermaid
graph TD
    subgraph UI [Capa de presentación / Clientes]
      REST[REST Controllers]
      Angular[Angular Frontend]
    end

    subgraph App [Application — Casos de uso]
      CU[CuentaUseCase]
      FU[FacturaUseCase]
      WU[WebhookUseCase]
      AU[AuthUseCase]
    end

    subgraph Domain [Domain — reglas puras de negocio]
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
      SWAG[Swagger / OpenAPI]
    end

    REST --> CU & FU & WU & AU
    Angular -.-> REST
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

**Reglas de la arquitectura hexagonal:**
- **Domain:** No depende de ninguna librería externa (ni de Spring). Contiene entidades, value objects, enums, servicios de dominio y puertos (interfaces).
- **Application:** Implementa los casos de uso. Depende solo de Domain.
- **Infrastructure:** Contiene los adaptadores (REST controllers, entidades JPA, seguridad, configuración). Depende de Application y Domain, pero nunca al revés.

---

### 2.2 Flujo de idempotencia de webhooks

```mermaid
sequenceDiagram
    participant C as Cliente / Proveedor
    participant WC as Webhook Controller
    participant WS as Webhook Service
    participant IR as Idempotency Repository (PostgreSQL UNIQUE key)
    participant BS as Business Service (Factura / Ledger)

    C->>WC: POST /api/v1/webhooks<br/>(Idempotency-Key, X-Signature, payload)
    WC->>WS: recibir(command)
    WS->>IR: existsByKey(idempotencyKey)?
    alt ya procesada
      IR-->>WS: Duplicado detectado → ignorar<br/>y devolver webhook existente
    else primera vez
      WS->>WS: validar HMAC-SHA256
      WS->>IR: persistir clave idempotente (UNIQUE)
      WS->>BS: procesar evento (pagar factura / ledger doble entrada)
      BS-->>WS: resultado
      WS->>WC: Webhook entregado (estado ENTREGADO)
    end
```

---

## 3. Estructura del monorepo

```
payflow-ledger/
├── backend-core/                              # Spring Boot 3, Java 21
│   ├── pom.xml                                # Maven build
│   ├── Dockerfile                             # Imagen Temurin 21 JRE, usuario no-root
│   ├── src/main/resources/
│   │   ├── application.yml                    # Configuración principal
│   │   └── db/migration/
│   │       ├── V1__schema.sql                 # Esquema: ledger, facturas, webhooks, usuarios, idempotency
│   │       └── V2__seed.sql                   # Semilla: admin, analista, cliente (BCrypt)
│   ├── src/main/java/com/payflow/ledger/backendcore/
│   │   ├── domain/                            # Capa pura (sin dependencias de Spring)
│   │   │   ├── model/                         # Cuenta, MovimientoLedger, Factura, WebhookEntregado, Usuario
│   │   │   │   ├── valueobjects/ Monto, IdempotencyKey
│   │   │   │   └── enums/ TipoMovimiento, EstadoFactura, EstadoWebhook
│   │   │   ├── port/in/                       # Puertos de entrada (casos de uso)
│   │   │   ├── port/out/                      # Puertos de salida (repositorios)
│   │   │   └── service/                       # Servicios de dominio
│   │   ├── application/                       # Casos de uso y comandos
│   │   │   ├── port/in/command/               # AbonarCommand, CargarCommand, CrearFacturaCommand, etc.
│   │   │   └── service/impl/                  # Implementaciones transaccionales
│   │   └── infrastructure/                    # Adaptadores
│   │       ├── config/                        # SecurityConfig, WebConfig, OpenApiConfig
│   │       ├── persistence/                   # Entidades JPA, repositorios, mappers, adaptadores
│   │       ├── security/                      # JwtService, filtro JWT, UserDetailsService, SecurityConfig
│   │       └── web/                           # Controladores REST, manejo global de errores
│   └── src/test/                              # Pruebas unitarias e integración
│
├── frontend/                                  # Angular 22 standalone + Tailwind CSS
│   ├── Dockerfile, nginx.conf, angular.json, package.json
│   ├── tsconfig.json, tailwind.config.js
│   └── src/app/
│       ├── core/                              # Modelos, servicios, AuthGuard, tokenInterceptor
│       ├── features/                          # Login, Dashboard, Facturas (list/detalle), Webhooks
│       └── layout/                            # Layout principal con navegación
│
├── ai-risk-service/                           # FastAPI, Python 3.12
│   ├── app/main.py, security.py, risk_engine.py
│   ├── Dockerfile, requirements.txt
│   └── tests/test_risk.py                     # Pruebas pytest
│
├── infra/                                     # Infraestructura
│   └── docker-compose.yml                     # 5 servicios con healthchecks y no-root
│
├── .github/workflows/
│   └── ci.yml                                 # GitHub Actions CI
│
├── .env.example (por servicio)                # Plantillas de variables de entorno
├── .gitignore
├── LICENSE
└── README.md
```

---

## 4. Módulos del sistema

### 4.1 Backend-core (Spring Boot 3 + Java 21)

| Característica | Implementación |
|----------------|----------------|
| **Arquitectura** | Hexagonal (Ports & Adapters) estricta |
| **Base de datos** | PostgreSQL 16 con Flyway para migraciones |
| **Caché / colas** | Redis 7 |
| **Ledger contable** | Doble entrada: cada abono/cargo registra `saldo_anterior` y `saldo_nuevo` |
| **Idempotencia** | `Idempotency-Key` con constraint `UNIQUE` en PostgreSQL |
| **Seguridad** | JWT + refresh token, BCrypt, RBAC (`ADMIN`, `ANALISTA`, `CLIENTE`), CORS estricto |
| **Documentación** | Swagger / OpenAPI en `/swagger-ui.html` |
| **Manejo de errores** | `GlobalExceptionHandler` centralizado |

### 4.2 Frontend (Angular 22 + Tailwind CSS)

| Módulo | Descripción |
|--------|-------------|
| **Dashboard** | Saldo disponible, movimientos recientes, exportación CSV, estados skeleton/empty/error |
| **Facturas** | Listado con filtros por estado, detalle, acciones emitir/pagar/anular |
| **Webhooks** | Panel de entregas, reintentos y errores |
| **Autenticación** | Login, JWT, AuthGuard, interceptor HTTP con renovación automática en 401 |
| **Diseño** | Responsivo, Tailwind CSS, estados de carga y error |

### 4.3 AI Risk Service (FastAPI + Python 3.12)

| Endpoint | Descripción |
|----------|-------------|
| `POST /api/v1/risk/analyze` | Clasifica transacciones atípicas (monto inusual, frecuencia alta) |
| `POST /api/v1/summary` | Genera resumen ejecutivo en español |
| `GET /health` | Healthcheck del servicio |

**Seguridad:** Protegido por cabecera `X-Service-Key`.  
**Integración LLM:** Desacoplada mediante `LLM_API_KEY`, `LLM_MODEL`, `LLM_BASE_URL`.  
**Fallback:** Modo determinista basado en reglas si no hay API key configurada.  
**Logs:** Nunca expone API keys ni datos sensibles.

---

## 5. Requisitos previos

### Para ejecutar con Docker (recomendado)
- [Docker](https://docs.docker.com/get-docker/) y [Docker Compose](https://docs.docker.com/compose/install/)

### Para ejecución local (desarrollo)
- **Java 21+** y [Maven](https://maven.apache.org/) (backend)
- **Node.js 22+** y npm (frontend)
- **Python 3.12+** y pip (ai-risk-service)
- **PostgreSQL 16+** y **Redis 7+** (si no usas Docker)

---

## 6. Instalación y ejecución rápida

### Paso 1: Clonar el repositorio

```bash
git clone https://github.com/alejandroalzatesena-arch/Payflow-Ledger-.git
cd Payflow-Ledger-
```

### Paso 2: Configurar variables de entorno

Cada servicio tiene su propio archivo `.env.example`. Copia y ajusta los valores:

```bash
# Backend
cp backend-core/.env.example backend-core/.env

# AI Risk
cp ai-risk-service/.env.example ai-risk-service/.env

# Frontend
cp frontend/.env.example frontend/.env
```

Edita los archivos `.env` con tus secretos (ej. `JWT_SECRET`, `AI_SERVICE_KEY`, `LLM_API_KEY` si usas proveedor LLM).

### Paso 3: Levantar todos los servicios

```bash
docker compose -f infra/docker-compose.yml up -d --build
```

### Paso 4: Verificar que todo esté funcionando

```bash
docker compose -f infra/docker-compose.yml ps
```

Deberías ver los 5 contenedores saludables (`healthy`).

### URLs de acceso

| Servicio | Puerto | URL |
|----------|--------|-----|
| Frontend (Angular) | 4200 | http://localhost:4200 |
| Backend API | 8080 | http://localhost:8080 |
| Swagger UI | 8080 | http://localhost:8080/swagger-ui.html |
| API v3 docs | 8080 | http://localhost:8080/v3/api-docs |
| AI Risk Service | 8001 | http://localhost:8001/health |
| PostgreSQL | 5432 | jdbc:postgresql://localhost:5432/payflow |
| Redis | 6379 | redis://localhost:6379 |

### Usuarios por defecto (seed)

| Usuario | Contraseña | Rol |
|---------|------------|-----|
| admin | admin | ADMIN |
| analista | analista | ANALISTA |
| cliente | cliente | CLIENTE |

*(Contraseñas hasheadas con BCrypt en `V2__seed.sql`)*

---

## 7. Ejecución en desarrollo (sin Docker)

### Backend (Maven)

```bash
cd backend-core

# Asegúrate de tener PostgreSQL y Redis corriendo en localhost
mvn -B spring-boot:run
```

### Frontend (Angular CLI)

```bash
cd frontend
npm ci
ng serve
# http://localhost:4200
```

### AI Risk Service (uvicorn)

```bash
cd ai-risk-service
pip install -r requirements.txt
uvicorn app.main:app --host 0.0.0.0 --port 8001 --reload
```

---

## 8. Endpoints de la API

### Autenticación (`/api/v1/auth`)

| Método | Endpoint | Descripción | Acceso |
|--------|----------|-------------|--------|
| POST | `/login` | Obtener access + refresh token | Público |
| POST | `/refresh` | Renovar access token con refresh token | Público |

### Cuentas y Ledger (`/api/v1/cuentas`)

| Método | Endpoint | Descripción | Acceso |
|--------|----------|-------------|--------|
| POST | `/{numeroCuenta}/abonar` | Abonar monto (doble entrada) | ADMIN, ANALISTA, CLIENTE |
| POST | `/{numeroCuenta}/cargar` | Cargo a cuenta | ADMIN, ANALISTA, CLIENTE |
| GET | `/{numeroCuenta}/saldo` | Consultar saldo disponible | ADMIN, ANALISTA, CLIENTE |
| GET | `/{numeroCuenta}/movimientos` | Listar movimientos de cuenta | ADMIN, ANALISTA, CLIENTE |

### Facturación (`/api/v1/facturas`)

| Método | Endpoint | Descripción | Acceso |
|--------|----------|-------------|--------|
| POST | `/` | Crear factura en BORRADOR | ADMIN, ANALISTA, CLIENTE |
| POST | `/{numeroFactura}/emitir` | Emitir factura | ADMIN, ANALISTA, CLIENTE |
| POST | `/{numeroFactura}/pagar` | Pagar factura | ADMIN, ANALISTA, CLIENTE |
| POST | `/{numeroFactura}/anular` | Anular factura | ADMIN, ANALISTA, CLIENTE |
| GET | `/{numeroFactura}` | Obtener detalle de factura | ADMIN, ANALISTA, CLIENTE |
| GET | `/`?estado=EMITIDA | Listar facturas (filtro opcional) | ADMIN, ANALISTA, CLIENTE |

### Webhooks (`/api/v1/webhooks`)

| Método | Endpoint | Descripción | Acceso |
|--------|----------|-------------|--------|
| POST | `/` | Recibir webhook entrante (HMAC + Idempotency-Key) | Público (validado por firma) |
| GET | `/` | Listar entregas de webhooks | ADMIN |
| POST | `/{webhookId}/reintentar` | Reintentar webhook fallido | ADMIN |

### AI Risk Service (`/api/v1`)

| Método | Endpoint | Descripción | Cabecera requerida |
|--------|----------|-------------|-------------------|
| POST | `/risk/analyze` | Analizar transacción | `X-Service-Key` |
| POST | `/summary` | Resumen ejecutivo en español | `X-Service-Key` |
| GET | `/health` | Healthcheck | — |

---

## 9. Flujo de idempotencia y doble entrada contable

### Doble entrada contable

El sistema **no sobrescribe saldos directamente**. Cada operación de abono o cargo genera un registro en `movimientos_ledger`:

```sql
saldo_nuevo = saldo_anterior + monto   -- abono
saldo_nuevo = saldo_anterior - monto   -- cargo
```

Esto permite auditoría completa, trazabilidad y recuperación ante fallos.

### Idempotencia de webhooks

1. El cliente envía un webhook con `Idempotency-Key` y `X-Signature` (HMAC-SHA256).
2. El servicio verifica si la clave ya fue procesada en la tabla `idempotency_keys` (constraint `UNIQUE`).
3. Si ya existe → se ignora el duplicado y se devuelve el webhook original.
4. Si es nuevo → se valida la firma HMAC, se procesa el evento y se marca la clave como procesada.

Esto **garantiza que no haya cobros duplicados** incluso si el cliente reenvía el mismo webhook.

---

## 10. Seguridad y autenticación

### JWT + Refresh Token

- **Access token:** Expiración corta (configurable, por defecto 24h).
- **Refresh token:** Expiración larga (por defecto 7 días).
- **Almacenamiento:** `localStorage` en el frontend, envío vía header `Authorization: Bearer <token>`.

### RBAC (Control de acceso basado en roles)

| Rol | Puede ver dashboard | Puede gestionar facturas | Puede gestionar webhooks (admin) |
|-----|---------------------|--------------------------|----------------------------------|
| ADMIN | ✅ | ✅ | ✅ |
| ANALISTA | ✅ | ✅ | ❌ |
| CLIENTE | ✅ (solo propias) | ✅ (solo propias) | ❌ |

### Otras medidas de seguridad

- CORS estricto (solo orígenes configurados)
- Contraseñas hasheadas con BCrypt
- Manejo global de errores (no expone stack traces internos)
- Webhooks validados con HMAC-SHA256
- Usuarios no-root en contenedores Docker

---

## 11. Pruebas

### Backend (Maven + JUnit 5 + Mockito + AssertJ)

```bash
cd backend-core
mvn -B test
```

**Suites de prueba incluidas:**

| Prueba | Qué valida |
|--------|------------|
| `CuentaServiceTest` | Abonos, cargos, consulta de saldo |
| `FacturaServiceTest` | Creación, emisión, pago, anulación de facturas |
| `WebhookIdempotencyTest` | Que no se dupliquen webhooks con misma clave |
| `SaldoConcurrenciaTest` | Concurrencia de saldos (1000 abonos paralelos sin pérdida de datos) |
| `RbacSecurityTest` | Que existan los roles ADMIN, ANALISTA, CLIENTE |
| `WebhookControllerTest` | Endpoint de recepción de webhooks |

### AI Risk Service (pytest)

```bash
cd ai-risk-service
pip install -r requirements.txt
pytest -q
```

**Pruebas incluidas:**
- Healthcheck responde 200
- Análisis sin `X-Service-Key` → 401
- Monto inusual → `es_atipica: true`
- Monto normal → `es_atipica: false`
- Resumen ejecutivo → contiene campo `resumen`

### CI (GitHub Actions)

El workflow `.github/workflows/ci.yml` ejecuta automáticamente en cada push/PR:
- Pruebas del backend con PostgreSQL como servicio
- Pruebas de ai-risk-service con pytest
- Build de frontend (opcional)

---

## 12. Integración continua (CI/CD)

El repositorio incluye un pipeline de GitHub Actions que:

1. ✅ Ejecuta pruebas del backend (Maven) con PostgreSQL efímero
2. ✅ Ejecuta pruebas de ai-risk-service (pytest)
3. ✅ Construye el frontend para producción
4. ✅ Valida que el código compile antes de hacer merge a `main`

**Rama protegida:** `main`  
**Flujo recomendado:** Crear rama `feature/...` → abrir Pull Request → revisar CI → merge a `main`

---

## 13. Variables de entorno

### backend-core (`.env`)

| Variable | Valor por defecto | Descripción |
|----------|-------------------|-------------|
| `SPRING_DATASOURCE_URL` | `jdbc:postgresql://localhost:5432/payflow` | URL de PostgreSQL |
| `SPRING_DATASOURCE_USERNAME` | `payflow` | Usuario de BD |
| `SPRING_DATASOURCE_PASSWORD` | `payflow` | Contraseña de BD |
| `JWT_SECRET` | *(requerido)* | Secreto para firmar JWT |
| `JWT_EXPIRATION_MS` | `86400000` | Expiración access token (ms) |
| `JWT_REFRESH_EXPIRATION_MS` | `604800000` | Expiración refresh token (ms) |
| `SERVER_PORT` | `8080` | Puerto del servidor |

### ai-risk-service (`.env`)

| Variable | Valor por defecto | Descripción |
|----------|-------------------|-------------|
| `SERVICE_KEY` | `dev-service-key-change-me` | Clave para proteger endpoints |
| `LLM_API_KEY` | *(vacío)* | Clave de proveedor LLM (opcional) |
| `LLM_MODEL` | `gpt-4o-mini` | Modelo de LLM |
| `LLM_BASE_URL` | `https://api.openai.com/v1` | URL base del proveedor LLM |

### frontend (`.env`)

| Variable | Valor por defecto | Descripción |
|----------|-------------------|-------------|
| `API_BASE_URL` | `http://localhost:8080` | URL del backend |

---

## 14. Contribución

¡Las contribuciones son bienvenidas! Sigue estos pasos:

1. **Fork** el repositorio
2. Crea una rama: `git checkout -b feature/tu-feature`
3. Realiza tus cambios y commit con [Conventional Commits](https://www.conventionalcommits.org/):
   - `feat:` nueva funcionalidad
   - `fix:` corrección de error
   - `docs:` documentación
   - `refactor:` refactorización sin cambios de funcionalidad
   - `test:` agregar o modificar pruebas
   - `chore:` tareas de mantenimiento
4. Push: `git push origin feature/tu-feature`
5. Abre un **Pull Request** hacia `main`

### Estructura de commit recomendada

```
tipo(alcance): descripción breve

Cuerpo opcional con más detalles.

Footer opcional (ej. BREAKING CHANGE, closes #123)
```

Ejemplo:
```
feat(backend): agregar endpoint de exportación CSV de movimientos
```

---

## 15. Licencia

Este proyecto está bajo la licencia **MIT**. Consulta el archivo `LICENSE` para más detalles.

---

## 16. Contacto

- **Autor:** Alejandro Alzate Sena — Arquitecto de Software
- **Repositorio:** https://github.com/alejandroalzatesena-arch/Payflow-Ledger-.git
- **Issues:** Para reportar bugs o solicitar funcionalidades, abre un issue en GitHub.

---

## ¿Qué debe tener un README normal? (Resumen de buenas prácticas)

Este README incluye todos los elementos recomendados para un proyecto de software profesional:

| Sección | Propósito | Estado |
|---------|-----------|--------|
| Título y descripción | Qué es el proyecto en una línea | ✅ |
| Badges | Tecnologías, licencia, estado de build | ✅ |
| Tabla de contenidos | Navegación rápida en proyectos largos | ✅ |
| Arquitectura | Diagramas y explicación de cómo funciona | ✅ |
| Estructura del proyecto | Mapa de carpetas y responsabilidades | ✅ |
| Requisitos previos | Qué se necesita instalar antes | ✅ |
| Instalación | Pasos paso a paso para ejecutar | ✅ |
| Endpoints | Documentación de la API | ✅ |
| Seguridad | Autenticación, autorización, protección de datos | ✅ |
| Pruebas | Cómo ejecutar el suite de pruebas | ✅ |
| CI/CD | Pipeline de integración continua | ✅ |
| Variables de entorno | Configuración por servicio | ✅ |
| Contribución | Guía para colaboradores externos | ✅ |
| Licencia | Términos de uso del código | ✅ |
| Contacto | ¿A quién escribir para dudas? | ✅ |

---

¡Gracias por usar **PayFlow Ledger**! 🚀