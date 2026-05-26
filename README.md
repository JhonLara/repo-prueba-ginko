# Ginko Payment Platform

API REST para gestionar proveedores y órdenes de pago, desarrollada como prueba técnica Backend Java Spring Boot.

## Stack

- Java 17
- Spring Boot 3.3.5
- Spring Web
- Spring Data JPA
- Bean Validation
- H2 en memoria
- Maven
- JUnit 5 y Mockito
- Springdoc OpenAPI

## Cómo ejecutar

```bash
mvn spring-boot:run
```

La aplicación inicia por defecto en:

```text
http://localhost:8080
```

## Swagger

La documentación OpenAPI está disponible en:

```text
http://localhost:8080/swagger-ui.html
```

## H2 Console

La consola de H2 está disponible en:

```text
http://localhost:8080/h2-console
```

Credenciales:

```text
JDBC URL: jdbc:h2:mem:ginko_payments
User: sa
Password: 
```

## Cómo ejecutar pruebas

```bash
mvn test
```

## Endpoints principales

### Proveedores

- `POST /api/providers`: crear proveedor.
- `GET /api/providers`: listar proveedores con paginación y filtro opcional por estado.
- `GET /api/providers/{id}`: consultar proveedor por identificador.
- `PUT /api/providers/{id}`: actualizar datos de proveedor.
- `PATCH /api/providers/{id}/status`: cambiar estado del proveedor.

### Órdenes de pago

- `POST /api/payment-orders`: crear orden de pago.
- `GET /api/payment-orders`: listar órdenes con paginación y filtros opcionales por estado y proveedor.
- `GET /api/payment-orders/{id}`: consultar orden por identificador.
- `GET /api/payment-orders/due-soon`: listar órdenes próximas a vencer.
- `PATCH /api/payment-orders/{id}/status`: transicionar estado de una orden.
- `GET /api/payment-orders/reports/paid-total`: reporte agregado de total pagado por proveedor en rango de fechas.

Hay ejemplos listos en el archivo `api.http`.

## Reglas de negocio implementadas

### Proveedores

- El número de identificación tributaria es único.
- Los proveedores se crean inicialmente en estado `ACTIVE`.
- El estado puede cambiar entre `ACTIVE` e `INACTIVE`.

### Órdenes de pago

- Solo se pueden crear órdenes para proveedores existentes.
- Solo se pueden crear órdenes para proveedores `ACTIVE`.
- El monto debe ser mayor que cero.
- El concepto es obligatorio y tiene máximo 250 caracteres.
- Si no se envía fecha de vencimiento, la orden vence 7 días después de su creación.
- Toda orden se crea inicialmente en estado `DRAFT`.
- Transiciones válidas:
  - `DRAFT` -> `APPROVED`
  - `APPROVED` -> `PAID`
  - `APPROVED` -> `REJECTED`
- Cualquier otra transición retorna error `400` con mensaje descriptivo.

## Manejo de errores

La API usa un manejador centralizado de excepciones con respuestas JSON uniformes.

Casos principales:

- `400 Bad Request`: validaciones o reglas de negocio incumplidas.
- `404 Not Found`: recurso inexistente.
- `409 Conflict`: conflictos de unicidad.
- `500 Internal Server Error`: errores inesperados.

Ejemplo:

```json
{
  "timestamp": "2026-05-25T12:00:00",
  "status": 400,
  "error": "Bad Request",
  "message": "Invalid transition from DRAFT to PAID",
  "path": "/api/payment-orders/1/status",
  "fieldErrors": null
}
```

## Decisiones de diseño

### Arquitectura en capas

Se eligió una arquitectura en capas clásica para mantener la solución simple, clara y fácil de explicar:

- `controller`: entrada HTTP y validación de DTOs.
- `service`: reglas de negocio y transacciones.
- `repository`: persistencia con Spring Data JPA.
- `domain`: entidades JPA y enums del dominio.
- `dto`: contratos de entrada y salida de la API.
- `exception`: excepciones de negocio y manejo centralizado.
- `config`: configuración transversal.

Esta decisión evita sobreingeniería y se alinea con el criterio del enunciado: separación de responsabilidades, código legible y entrega ejecutable.

### DTOs separados de entidades

Los controladores no exponen entidades directamente. Se usan DTOs para mantener estable el contrato HTTP y evitar acoplar la API al modelo de persistencia.

### H2 en memoria

Se usa H2 porque es la opción preferida en el enunciado y permite ejecutar la prueba sin infraestructura adicional.

### Reporte agregado opcional

Se implementó el reporte de total pagado por proveedor en un rango de fechas como funcionalidad adicional de prioridad media.

### Órdenes próximas a vencer

Se implementó el endpoint de órdenes próximas a vencer. La regla definida es: una orden está próxima a vencer si se encuentra en estado `DRAFT` o `APPROVED` y su `dueDate` está entre la fecha actual y la fecha actual más el número de días indicado en el parámetro `days`.

### Idempotencia en creación de órdenes

Se implementó idempotencia mediante el header `Idempotency-Key` en `POST /api/payment-orders`. Si una solicitud se repite con la misma llave, la API retorna la orden ya creada en lugar de crear una duplicada.

### Concurrencia en transición de órdenes

La entidad `PaymentOrder` incluye `@Version` para habilitar bloqueo optimista en actualizaciones concurrentes. Los conflictos de concurrencia se responden como `409 Conflict`.

## Pruebas incluidas

- Pruebas unitarias de reglas de negocio en `PaymentOrderServiceTest`.
- Prueba de integración de endpoint crítico en `ProviderControllerIntegrationTest`.

## Pendientes o mejoras posibles

- Datos iniciales de ejemplo mediante perfil local.
