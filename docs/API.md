# TradeBridge gateway reference

Send JSON to http://127.0.0.1:7000/api. Paths below are relative to that base. Protected calls carry `Authorization: Bearer <JWT>`. A successful login issues an eight-hour token. Use `Content-Type: application/json` and send an empty object for action calls. Browser clients use port 5173 on 127.0.0.1 or localhost. OPTIONS runs before authentication. The gateway issues a request ID for each business call.

The response envelope contains `code`, `message`, `data` and `traceId`. For error handling use the HTTP status and numeric code. The Vue client maps the code into the active language. See scripts/client.mjs for a runnable request helper and scripts/business.mjs for the transaction sequence.

## Public and account routes

| Method and path | Caller | Input and result |
|---|---|---|
| POST /auth/register | Public | `{"email":"new@example.test","password":"<new password>","name":"Dana"}` creates a customer and returns a profile. Passwords need at least 8 characters and at most 72 UTF-8 bytes. |
| POST /auth/login | Public | Send email and password. Returns token and user. |
| GET /products?locale=en | Public | Active catalogue. English and Chinese fields are both available. Admins may append `&all=true` for inactive products. |
| GET /products/{id}?locale=zh-CN | Public | One active product. Product ID and locale determine the cache entry. |
| GET /store | Public | Store notice, checkout limit, unpaid expiry and service start time. |
| GET /me | Customer | Current profile. |
| PUT /me | Customer | `{"name":"Dana"}` updates the display name. |
| GET /me/addresses | Customer | Owned addresses. |
| POST /me/addresses | Customer | `{"detail":"Campus Road, room 201"}` adds an address and returns the list. |
| PUT /me/addresses | Customer | `{"id":1,"detail":"Campus Road, room 202"}` updates an owned record. |

## Cart and orders

All calls in this section require the customer role. IDs in examples refer to the original demonstration seed.

| Method and path | Input and result |
|---|---|
| GET /cart/items | Current cart lines. |
| PUT /cart/items | `{"productId":1,"quantity":2}` sets the desired quantity. |
| DELETE /cart/items?productId=1 | Remove a product and return the cart. |
| POST /orders | Add `Idempotency-Key: <new UUID>`. Example body below. |
| GET /orders | Customer order history, excluding failed and pending attempts. |
| GET /orders/{id} | Stored customer, address, product snapshots, history, total, currency and identifiers. |
| POST /orders/{id}/mock-payment | CREATED → PAID. The optional `?fail=true` simulates refusal. |
| POST /orders/{id}/cancel | CREATED → CANCELLED. The reservation is released once. |
| POST /orders/{id}/confirm-receipt | SHIPPED → COMPLETED. |

```json
{"addressId":1,"items":[{"productId":1,"quantity":2}]}
```

For Amira on fresh data the two headphones cost CNY 658. Reuse a key only for the same request. Replays return the existing result when available. Reservation uses the order ID and current product rows. On a timeout, check the order before starting a new checkout. Adding `"interrupt":true` in the demo profile simulates a failure after reservation. The scheduled task checks pending orders older than 12 seconds and retries outstanding releases.

## Store operations

These calls require the administrator role.

| Method and path | Input and result |
|---|---|
| POST /admin/products | Create a product from the object below. The server assigns its ID. |
| PUT /admin/products | Send the same fields with an existing ID. Use the stock endpoint for quantity changes. |
| DELETE /admin/products?id=14 | Deactivate the listing. Historical orders retain their snapshots. |
| PUT /admin/stock/{id} | `{"stock":12}` sets available units. Changes clear catalogue entries across languages. |
| GET /admin/customers | List customer ID, name, active status, creation time and benchmark flag. Requires administrator access. Excludes addresses, emails and password hashes. |
| GET /admin/orders | List visible store orders. |
| POST /admin/orders/{id}/dispatch | PAID → SHIPPED. |
| GET /admin/summary | Paid sales, order counts, dispatch backlog and low-stock records. |

```json
{"id":0,"en":"Study headphones","zh":"学习耳机","description":"Adjustable headband.","chinese":"可调节头梁。","category":"tech","image":"6-2","price":325.00,"stock":8,"active":true}
```

Category keys are paper, writing, tech, tools and everyday. The image key selects a local WebP file in front-end/public/assets/products.

## Assistant and diagnostics

| Method and path | Caller and result |
|---|---|
| POST /chat/customer | Public catalogue and policy answers. Personal orders require the signed-in owner. |
| POST /chat/admin | Administrators can request summaries, low-stock information and product drafts. |
| GET /demo/lb | Demo administrator. Returns the responding user instance ID and port. |
| GET /demo/protection?fail=true | Demo administrator. Trigger the controlled failure. Omit the query after five seconds to check recovery. |
| GET /demo/cache | Demo administrator. Product reads, misses, hits and cache implementation. |
| GET /demo/recovery | Demo administrator. Recent interrupted orders, state, outstanding recovery flag and trace. |

```json
{"message":"Compare headphones and mouse","locale":"en","session":"","offline":false}
```

An empty session starts a conversation. Standalone greetings, small talk and help requests return SOCIAL with localized text. These replies work without Gemini, have no business source and support the translation button. A greeting followed by a store question uses the normal business rules. MISSING includes a request for clarification. Reuse its returned session ID for subsequent questions under the same account and role. Locale can be en or zh-CN. Responses include mode, generated text, retrieved facts, source, observation time, language and a draft flag. In demo mode `offline` simulates a provider timeout. The assistant has read access only. Internal service routes are outside the web API.

## Response codes

| Code | Interpretation |
|---|---|
| 0 | Success |
| 400 | Invalid fields, quantity or limit |
| 401 | Missing, invalid or expired authentication |
| 403 | Role or ownership denied |
| 404 | Missing or hidden resource, including a different customer's order |
| 409 | Conflict, such as an existing email |
| 4101 | Insufficient stock |
| 4102 | Request key reused with different data |
| 4103 | Invalid transition or reservation state |
| 4104 | Previous request still pending |
| 4105 | Simulated payment refusal |
| 429 | Local request limit reached |
| 500 | Unexpected application failure |
| 503 | Dependency unavailable or checkout fallback |
| 5105 | Interrupted checkout pending recovery or previously failed |

Codes 4101–4105 accompany HTTP 409. Code 5105 accompanies HTTP 503. A provider outage can still return a successful chat envelope with a labelled FAQ, configuration or capacity message.
