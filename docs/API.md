# Public API

Gateway http://localhost:7000. JSON responses contain code, message, data and traceId. Protected requests use Authorization Bearer JWT. Checkout requires Idempotency-Key.

| Route | Access |
| --- | --- |
| POST /api/auth/register; POST /api/auth/login | Public; customer creation and token issuance |
| GET /api/products; GET /api/products/{id} | Public; catalog/detail; locale parameter |
| GET/PUT /api/me; GET/POST/PUT /api/me/addresses | Customer; own profile/address only |
| GET/PUT/DELETE /api/cart/items | Customer; own cart |
| POST /api/orders; GET /api/orders; GET /api/orders/{id} | Customer; create or query own aggregate orders |
| POST /api/orders/{id}/mock-payment; /cancel; /confirm-receipt | Owner; enforce state and idempotency |
| POST/PUT/DELETE /api/admin/products; PUT /api/admin/stock/{id} | Admin; validated catalog and stock updates |
| GET /api/admin/orders; POST /api/admin/orders/{id}/dispatch; GET /api/admin/summary | Admin; order operations and summaries |
| POST /api/chat/customer; POST /api/chat/admin | Customer/public knowledge or admin-specific tools as authorized |
| GET /api/demo/lb; GET /api/demo/protection | Admin, demo profile only; instance-port and controlled fallback evidence |

## Responsibilities

| Module | Data and function | Port |
| --- | --- | --- |
| common | DTOs, Result envelope, error codes, validation and shared contracts; library, not a running service | — |
| service-user | Users, addresses, password hashes, JWT issuance; provider | 8071, 8072 |
| service-product | Bilingual products, stock, reservations, catalog cache; provider | 8081 |
| service-order | Carts, order snapshots, mock payments, state history; core consumer/orchestrator | 8091 |
| service-assistant | Knowledge retrieval, bilingual chat, authorized read tools, audit metadata; consumer/provider | 8092 |
| api-gateway | lb:// service routes, JWT filter, request ID and CORS | 7000 |
| front-end | Vue customer and admin views | 5173 |