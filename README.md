# Spring Boot PBAC (Permission-Based Access Control) Demo

A comprehensive Spring Boot 4 / Java 25 application demonstrating granular policy-based / permission-based access control (PBAC) combined with a Single CRUD Controller, **stateless JWT Authentication**, and **Redis Token Revocation**.

## Base Package & Conventions
- Base package: `id.adiputera.demo.pbac`
- Full JavaDoc documentation on all classes, interfaces, and methods (`@author Yusuf F. Adiputera`).

---

## Authentication & Token Revocation (`/api/auth`)

The application uses **Auth0 `java-jwt:4.6.0`** and **Redis** for stateless authentication with immediate token revocation capabilities.

### Endpoints
| HTTP Method | Endpoint | Description | Payload / Header |
| :--- | :--- | :--- | :--- |
| `POST` | `/api/auth/login` | Authenticates credentials and issues Access/Refresh tokens | `{"username": "...", "password": "..."}` |
| `POST` | `/api/auth/refresh` | Issues new Access & Refresh token pair and revokes old refresh token | `{"refreshToken": "..."}` |
| `POST` | `/api/auth/logout` | Revokes both Access and Refresh tokens in Redis | Header: `Authorization: Bearer <token>`, Body: `{"refreshToken": "..."}` |

### JWT Configuration & Stateless PBAC
Access tokens embed the user's `userId`, `username`, `roles`, and complete set of `permissions` directly in the JWT claims. When a request arrives, `JwtAuthenticationFilter`:
1. Verifies the JWT signature.
2. Checks **Redis** (`revoked:token:<jti>`) to ensure the token has not been logged out or revoked.
3. Populates `UserContextHolder` with permissions so `PbacAspect` evaluates access statelessly without extra database hits.

### Configurable Expiration
Token validity can be configured in `application.yml` (or environment variables):
```yaml
pbac:
  jwt:
    access-token-validity-seconds: 3600    # 1 hour access token validity
    refresh-token-validity-seconds: 86400  # 1 day refresh token validity
```

### Password Verification Policy (`PasswordType`)
`UserModel` supports two password storage modes via `PasswordType`:
- `PLAIN`: Direct string comparison.
- `PBKDF2`: High-security `PBKDF2WithHmacSHA256` hashing (used by seeded accounts like `cms_user`).

---

## Domain Models

1. **PermissionModel (`permissions`)**
   - Contains granular dynamic access permission codes (e.g., `read_list_ProductModel`, `read_detailed_ProductModel`, `create_ProductModel`, `update_ProductModel`, `delete_ProductModel`).
2. **RoleModel (`roles`)**
   - Contains role code, name, and a set of assigned `PermissionModel` entities (e.g., `ROLE_CMS`, `ROLE_CUSTOMER`, `ROLE_EMPLOYEE`, `ROLE_PRODUCT_MANAGER`, `ROLE_PRODUCT_VIEWER`).
3. **UserModel (`users`)**
   - Base entity representing user accounts with assigned `RoleModel` entities, `password`, and `passwordType`.
4. **CustomerModel (`customers` extends `users`)**
   - Extends `UserModel` with `email` and `phone`. Enforces automatic assignment of `ROLE_CUSTOMER`.
5. **EmployeeModel (`employees` extends `users`)**
   - Extends `UserModel` with `employeeId`. Roles are explicitly assigned by the caller.
6. **Content / Resource Models**
   - **ProductModel (`products`)**: Catalog management (`code`, `name`, `description`, `price`, `imageUrl`).
   - **ArticleModel (`articles`)**: CMS article management (`title`, `slug`, `content`, `author`).
   - **EventModel (`events`)**: CMS event management (`title`, `description`, `location`, `eventDate`).

---

## Single CRUD Controller (`/api/items/{type}`)

Following the reference pattern from `dummy-storefront-cms/cms-backend`, all JPA entity types are managed through a unified **Single CRUD Controller**:

| HTTP Method | Endpoint | Description | Dynamic Permission Evaluated |
| :--- | :--- | :--- | :--- |
| `GET` | `/api/items/{type}` | List items of `{type}` | `"read_list_" + type` |
| `GET` | `/api/items/{type}/{id}` | Get item detail of `{type}` by `id` | `"read_detailed_" + type` |
| `POST` | `/api/items/{type}` | Create new item of `{type}` | `"create_" + type` |
| `PUT` | `/api/items/{type}/{id}` | Update item of `{type}` by `id` | `"update_" + type` |
| `DELETE` | `/api/items/{type}/{id}` | Delete item of `{type}` by `id` | `"delete_" + type` |

---

## Audit Logging System (`/api/audit-logs`)

The application implements a production-grade, asynchronous **Audit Logging** engine (`AuditLogModel` & `AuditLogEntryModel`) integrated directly into `GenericEntityService`. Every CRUD operation automatically captures detached state snapshots and request context, publishing an `AuditLogEvent` evaluated after transaction commit.

### Key Features
1. **Asynchronous & Transactional (`AFTER_COMMIT`)**:
   - Evaluated using `@TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)` paired with `@Async("auditTaskExecutor")` and `REQUIRES_NEW` propagation. If a database transaction rolls back, no false audit records are persisted.
2. **Correlation Tracking (`X-Correlation-Id`)**:
   - `AuditCorrelationFilter` extracts the `X-Correlation-Id` HTTP header (or auto-generates a UUID) and attaches it to MDC (`correlationId`), response headers, and all associated audit rows.
3. **Parent-Child Hierarchy for List Reads (`READ_LIST`)**:
   - Queries returning multiple items (`GET /api/items/{type}`) generate a top-level parent `AuditLogModel` record (`operation: READ_LIST`, `primaryKey: null`) containing nested child records (`children`) for each returned domain entity.
4. **Field-Level Diffing (`entries`)**:
   - `CREATE` and `UPDATE` operations generate detailed `AuditLogEntryModel` rows recording `fieldName`, `oldValue`, and `newValue`.
   - **Scale-Insensitive Diffing**: Built-in comparison (`areValuesDifferent()`) compares numbers via `BigDecimal.compareTo()`, ensuring formatting variations (e.g., `150.0` vs `150.00`) do not trigger false-positive update entries.

### Endpoints
| HTTP Method | Endpoint | Description | Required PBAC Permission |
| :--- | :--- | :--- | :--- |
| `GET` | `/api/audit-logs` | Retrieve top-level audit log records or filter by `?correlationId=...` | `read_list_AuditLogModel` |
| `GET` | `/api/audit-logs/{id}` | Retrieve detailed audit log record including `children` and `entries` | `read_detailed_AuditLogModel` |

---

## Testing API Flows with curl

### 1. Login to receive Access & Refresh Tokens
```bash
TOKEN_JSON=$(curl -s -X POST http://localhost:8081/api/auth/login \
     -H "Content-Type: application/json" \
     -d '{"username": "cms_user", "password": "password123"}')

ACCESS_TOKEN=$(echo $TOKEN_JSON | python3 -c "import sys, json; print(json.load(sys.stdin)['data']['accessToken'])")
REFRESH_TOKEN=$(echo $TOKEN_JSON | python3 -c "import sys, json; print(json.load(sys.stdin)['data']['refreshToken'])")
```

### 2. Access Protected Resource with Correlation ID
```bash
curl -i -H "Authorization: Bearer $ACCESS_TOKEN" \
     -H "X-Correlation-Id: demo-correlation-001" \
     http://localhost:8081/api/items/ProductModel
```

### 3. Create & Update Item to Trigger Audit Logs
```bash
# Create Product
CREATE_RESP=$(curl -s -X POST http://localhost:8081/api/items/ProductModel \
     -H "Authorization: Bearer $ACCESS_TOKEN" \
     -H "Content-Type: application/json" \
     -H "X-Correlation-Id: demo-create-001" \
     -d '{"code":"PROD-AUDIT-01","name":"Audit Product","description":"Initial","price":199.99}')

# Update Product
PROD_ID=$(echo $CREATE_RESP | python3 -c "import sys, json; print(json.load(sys.stdin)['data']['id'])")
curl -s -X PUT http://localhost:8081/api/items/ProductModel/$PROD_ID \
     -H "Authorization: Bearer $ACCESS_TOKEN" \
     -H "Content-Type: application/json" \
     -H "X-Correlation-Id: demo-update-001" \
     -d '{"code":"PROD-AUDIT-01","name":"Audit Product Updated","description":"Updated","price":199.99}'
```

### 4. Query Audit Logs by Correlation ID
```bash
# View Audit Log for the Update operation
curl -s -X GET "http://localhost:8081/api/audit-logs?correlationId=demo-update-001" \
     -H "Authorization: Bearer $ACCESS_TOKEN"
```

### 5. Rotate Refresh Token & Logout
```bash
# Refresh Token
curl -X POST http://localhost:8081/api/auth/refresh \
     -H "Content-Type: application/json" \
     -d "{\"refreshToken\":\"$REFRESH_TOKEN\"}"

# Logout
curl -X POST http://localhost:8081/api/auth/logout \
     -H "Authorization: Bearer $ACCESS_TOKEN" \
     -H "Content-Type: application/json" \
     -d "{\"refreshToken\":\"$REFRESH_TOKEN\"}"
```
