# Requirements and verification

| Source | Requirement | Implementation | Verification | Evidence | Status |
| --- | --- | --- | --- | --- | --- |
| R01 S1 §1, §3.1 | Real distributed system, not only CRUD | service-order | §2, §5; T02 | Pending | NOT TESTED |
| R02 S1 §3.2 | Core collaboration of at least two services | service-order | §4–5; T02 | Pending | NOT TESTED |
| R03 S1 §3.2 | Real rules and state changes | service-product | §5; T03–T05 | Pending | NOT TESTED |
| R04 S1 §3.2 | One aggregate from multiple services | service-order | §5; T02 | Pending | NOT TESTED |
| R05 S1 §3.2 | At least three visible governance effects | api-gateway | §8, §10; T06–T10 | Pending | NOT TESTED |
| R06 S1 §4.1 | Vue or React | front-end/src | §3; Vue 3 build and T11 | Pending | NOT TESTED |
| R07 S1 §4.1 | Component structure and at least two views | front-end/src | §3; multiple customer/admin views, T11 | Pending | NOT TESTED |
| R08 S1 §4.1 | HTTP through gateway, show aggregate data | front-end/src | §3–6; T02, T06 | Pending | NOT TESTED |
| R09 S1 §4.1 | Forms, feedback, refresh, loading/error | front-end/src | §3; T11 | Pending | NOT TESTED |
| R10 S1 §4.2 | Spring Boot plus Spring Cloud | pom.xml | §4; build and dependency evidence | Pending | NOT TESTED |
| R11 S1 §4.2, §6.1 | Three business services plus common module | pom.xml | §4; three core plus assistant, T01 | Pending | NOT TESTED |
| R12 S1 §4.2, §6.1 | Provider/consumer separation and gateway | Design.md | §4; architecture and T02 | Pending | NOT TESTED |
| R13 S1 §6.2 | All business services in Nacos | infra | §4, §8; T01 | Pending | NOT TESTED |
| R14 S1 §4.2, §6.2 | Feign/RestTemplate and at least two remote calls | service-order | §4–5; UserClient and ProductClient trace, T02 | Pending | NOT TESTED |
| R15 S1 §6.2 | Two provider instances and port-hit evidence | service-user | §4, §8; T07 | Pending | NOT TESTED |
| R16 S1 §4.2, §6.2 | Spring Cloud Gateway, unified routing/auth | api-gateway | §4, §6; T06 | Pending | NOT TESTED |
| R17 S1 §6.2 | Sentinel rules on endpoint and fallback | service-order | §8; T08 | Pending | NOT TESTED |
| R18 S1 §6.2 | Query cache with visible hit explanation | service-product | §8; T09 | Pending | NOT TESTED |
| R19 S1 §6.2 advanced | Dynamic Nacos Config setting | service-order | §4, §8; T10 | Pending | NOT TESTED |
| R20 S1 §6.2 | Login token issuance/protected validation | service-user | §6; T06 | Pending | NOT TESTED |
| R21 S1 §4.3 recommendation | Course-compatible versions | pom.xml | §4, §9; lock remaining versions after startup | Pending | NOT TESTED |
| R22 S1 §4.3 recommendation | H2 MySQL mode and MyBatis-Plus | db | §4–5; schema/startup evidence | Pending | NOT TESTED |
| R23 S1 §6.3 | Request→calls→rules→persistence→aggregate, repeatable | service-order | §5, §8–9; T02–T05 | Pending | NOT TESTED |
| R24 S1 §7.1 | Runnable complete frontend/backend and builds | scripts | §9; T14 | Pending | NOT TESTED |
| R25 S1 §7.1 | README exact environment and startup order | README.md | §9; T14 | Pending | NOT TESTED |
| R26 S1 §7.1 | README endpoint list and demo paths | API.md | §6, §9–10; reproduction review | Pending | NOT TESTED |
| R27 S1 §7.1 | DB initialization and easy reproduction | scripts | §4, §9; T14 | Pending | NOT TESTED |
| R28 S1 §7.2 | Real recording; recommended 5–8 minutes | 07_DEMONSTRATION | §10; target 7:50 | Pending | NOT TESTED |
| R29 S1 §7.2 | Startup and Nacos registered instances in video | 07_DEMONSTRATION | §10 first segment; T01 | Pending | NOT TESTED |
| R30 S1 §7.2 | Login through complete business flow in UI | 07_DEMONSTRATION | §10 second segment; T02 | Pending | NOT TESTED |
| R31 S1 §7.2 | At least three governance effects in video | 07_DEMONSTRATION | §10 third segment; T06–T10 | Pending | NOT TESTED |
| R32 S1 §7.2 | Core classes/methods code walkthrough | 07_DEMONSTRATION | §5, §10; align to final source | Pending | NOT TESTED |
| R33 S1 §7.3 | 10–12-slide recommendation and title/background | 06_PRESENTATION | §10; slides 1–3 of 12 | Pending | NOT TESTED |
| R34 S1 §7.3 | Architecture, decomposition, technologies/versions | 06_PRESENTATION | §10; slides 4–6 | Pending | NOT TESTED |
| R35 S1 §7.3 | Core flow/code and governance results | 06_PRESENTATION | §10; slides 7–9 | Pending | NOT TESTED |
| R36 S1 §7.3 | Problems, summary/contributions, API/run appendix | 06_PRESENTATION | §10; slides 10–12 | Pending | NOT TESTED |
| R37 S1 §8 | Six implementation milestones | Changes.md | §9; gate deliverables | Pending | NOT TESTED |
| R38 S1 §9 | Business completeness, architecture, front-end quality, code quality, recording and slides | 04_TESTING_AND_VERIFICATION | §2–10; functional tests and deliverable review | Pending | NOT TESTED |
| R39 S1 §10 | OPTIONS/CORS, header JWT, path scope, version/config pitfalls | api-gateway | §4, §6, §8–9; T06, T10 | Pending | NOT TESTED |
| R40 S1 §1, §7, §11 | Consistent code/video/PPT and use of reference context | README.md | §9–10; commit-linked evidence and attribution | Pending | NOT TESTED |
| T01 §8 | Startup and Nacos | infra | All four business services visible; user has two healthy instances | Pending | NOT TESTED |
| T02 §8 | Complete core transaction | service-order | Login, create, mock-pay, dispatch, receive; aggregate UI plus trace shows user/product remote calls and stored states | Pending | NOT TESTED |
| T03 §8 | Validation and concurrency | service-product | Zero/negative quantity, inactive or missing product, insufficient stock rejected; two buyers compete for stock 1 and at most one succeeds | Pending | NOT TESTED |
| T04 §8 | Idempotency and lifecycle | service-order | Duplicate checkout/payment does not duplicate effect; invalid transitions rejected; cancel/expiry releases stock once | Pending | NOT TESTED |
| T05 §8 | Partial failure recovery | service-order | Inject failure after reservation; reconciler restores consistency with logs and final stock/order state | Pending | NOT TESTED |
| T06 §8 | Gateway, JWT and CORS | api-gateway | UI requests show port 7000; OPTIONS passes; missing/expired JWT gives 401; customer admin-access gives 403; customer B cannot read A's order | Pending | NOT TESTED |
| T07 §8 | Load balancing | service-user | Repeated demo calls via order service hit user ports 8071 and 8072; show distinct instance IDs, not an assumed strict alternating sequence | Pending | NOT TESTED |
| T08 §8 | Sentinel | service-order | Saved checkout flow rule triggers blockHandler; controlled dependency failures open circuit and trigger fallback; show recovery after window | Pending | NOT TESTED |
| T09 §8 | Cache | service-product | Same catalog query: first miss then hit with query counter/log evidence; admin edit invalidates cache and next query returns new value | Pending | NOT TESTED |
| T10 §8 | Nacos Config | service-order | Change store.notice or checkout.maxItems; refreshed value/rule appears without restarting service, with before/after evidence | Pending | NOT TESTED |
| T11 §8 | Front end and translation | front-end/src | All §3 views/states work in both languages; preference and cart persist through language switch | Pending | NOT TESTED |
| T12 §8 | AI utility and grounding | service-assistant | Product/FAQ and own-order answer for customer; low-stock/sales answer and bilingual draft for admin; displayed sources agree with seeded data | Pending | NOT TESTED |
| T13 §8 | AI isolation and failure | service-assistant | Cross-customer/admin-data requests denied regardless of prompt language; missing evidence disclosed; provider timeout gives labeled fallback | Pending | NOT TESTED |
| T14 §8 | Clean reproduction | scripts | Documented script builds/starts the system, initializes data, runs smoke checks; second person reproduces without author edits | Pending | NOT TESTED |
| §5.1 | The gateway validates the JWT and forwards the request with a trace ID. Sentinel applies the checkout rule. Invalid/expired credentials return 401; forbidden roles return 403. | service-order | T02–T06 | Pending | NOT TESTED |
| §5.2 | OrderService first checks the customer-scoped idempotency key and request hash. Repeating the same request returns its existing result; reusing the key with a different payload returns a conflict. It persists an internal PENDING order and calls UserClient to verify active user and address ownership. | service-order | T02–T06 | Pending | NOT TESTED |
| §5.3 | ProductClient retrieves authoritative product prices/status and atomically reserves all requested quantities using order ID as reservation key. ProductService checks positive quantities, active products and sufficient available stock. Client-submitted prices are ignored. | service-order | T02–T06 | Pending | NOT TESTED |
| §5.4 | OrderService calculates line totals and total using decimal arithmetic, stores product/price/address snapshots, and changes the order to CREATED (unpaid). This flow calls both UserClient and ProductClient before returning the order. | service-order | T02–T06 | Pending | NOT TESTED |
| §5.5 | Return one aggregate containing orderId, status, customer summary, product summaries, quantity, unit price, line totals, total, currency and traceId. The Vue order detail displays the returned aggregate immediately. | service-order | T02–T06 | Pending | NOT TESTED |
| §5.6 | Simulated payment moves CREATED to PAID. Admin dispatch moves PAID to SHIPPED; owner confirmation moves SHIPPED to COMPLETED. Customer cancellation or configured unpaid expiry moves CREATED to CANCELLED and releases reserved stock once. | service-order | T02–T06 | Pending | NOT TESTED |
| §3 Login/register | Form validation, loading, incorrect-credential feedback, safe redirect after login | front-end/src | T11 at 375 and 1440 | Pending | NOT TESTED |
| §3 Catalog and product detail | Search/category filter, pagination, bilingual descriptions, stock indication and empty results | front-end/src | T11 at 375 and 1440 | Pending | NOT TESTED |
| §3 Cart and checkout | Quantity updates, address selection, server-confirmed totals, duplicate-submit protection, insufficient-stock feedback | front-end/src | T11 at 375 and 1440 | Pending | NOT TESTED |
| §3 Order list and detail | Refresh, aggregate customer/product/order display, eligible state actions, simulated payment label | front-end/src | T11 at 375 and 1440 | Pending | NOT TESTED |
| §3 Admin dashboard/catalog/orders | Validated forms, confirmed stock edits, paid-order dispatch, list refresh and unauthorized-state feedback | front-end/src | T11 at 375 and 1440 | Pending | NOT TESTED |
| §3 Customer/admin chat panels | Role-specific prompts, bilingual replies, source labels, loading/retry/unavailable states | front-end/src | T11 at 375 and 1440 | Pending | NOT TESTED |
| §3 UI | loading | front-end/src | T11 browser state | Pending | NOT TESTED |
| §3 UI | success | front-end/src | T11 browser state | Pending | NOT TESTED |
| §3 UI | empty | front-end/src | T11 browser state | Pending | NOT TESTED |
| §3 UI | validation error | front-end/src | T11 browser state | Pending | NOT TESTED |
| §3 UI | unauthorized | front-end/src | T11 browser state | Pending | NOT TESTED |
| §3 UI | network failure | front-end/src | T11 browser state | Pending | NOT TESTED |
| §6 | POST /api/auth/register • Public; customer creation and token issuance | service-user | Gateway integration T02–T13 | Pending | NOT TESTED |
| §6 | POST /api/auth/login • Public; customer creation and token issuance | service-user | Gateway integration T02–T13 | Pending | NOT TESTED |
| §6 | GET /api/products • Public; catalog/detail; locale parameter | service-product | Gateway integration T02–T13 | Pending | NOT TESTED |
| §6 | GET /api/products/{id} • Public; catalog/detail; locale parameter | service-product | Gateway integration T02–T13 | Pending | NOT TESTED |
| §6 | GET /api/me • Customer; own profile/address only | service-user | Gateway integration T02–T13 | Pending | NOT TESTED |
| §6 | PUT /api/me • Customer; own profile/address only | service-user | Gateway integration T02–T13 | Pending | NOT TESTED |
| §6 | GET /api/me/addresses • Customer; own profile/address only | service-user | Gateway integration T02–T13 | Pending | NOT TESTED |
| §6 | POST /api/me/addresses • Customer; own profile/address only | service-user | Gateway integration T02–T13 | Pending | NOT TESTED |
| §6 | PUT /api/me/addresses • Customer; own profile/address only | service-user | Gateway integration T02–T13 | Pending | NOT TESTED |
| §6 | GET /api/cart/items • Customer; own cart | service-order | Gateway integration T02–T13 | Pending | NOT TESTED |
| §6 | PUT /api/cart/items • Customer; own cart | service-order | Gateway integration T02–T13 | Pending | NOT TESTED |
| §6 | DELETE /api/cart/items • Customer; own cart | service-order | Gateway integration T02–T13 | Pending | NOT TESTED |
| §6 | POST /api/orders • Customer; create or query own aggregate orders | service-order | Gateway integration T02–T13 | Pending | NOT TESTED |
| §6 | GET /api/orders • Customer; create or query own aggregate orders | service-order | Gateway integration T02–T13 | Pending | NOT TESTED |
| §6 | GET /api/orders/{id} • Customer; create or query own aggregate orders | service-order | Gateway integration T02–T13 | Pending | NOT TESTED |
| §6 | POST /api/orders/{id}/mock-payment • Owner; enforce state and idempotency | service-order | Gateway integration T02–T13 | Pending | NOT TESTED |
| §6 | POST /api/orders/{id}/cancel • Owner; enforce state and idempotency | service-order | Gateway integration T02–T13 | Pending | NOT TESTED |
| §6 | POST /api/orders/{id}/confirm-receipt • Owner; enforce state and idempotency | service-order | Gateway integration T02–T13 | Pending | NOT TESTED |
| §6 | POST /api/admin/products • Admin; validated catalog and stock updates | service-product | Gateway integration T02–T13 | Pending | NOT TESTED |
| §6 | PUT /api/admin/products • Admin; validated catalog and stock updates | service-product | Gateway integration T02–T13 | Pending | NOT TESTED |
| §6 | DELETE /api/admin/products • Admin; validated catalog and stock updates | service-product | Gateway integration T02–T13 | Pending | NOT TESTED |
| §6 | PUT /api/admin/stock/{id} • Admin; validated catalog and stock updates | service-product | Gateway integration T02–T13 | Pending | NOT TESTED |
| §6 | GET /api/admin/orders • Admin; order operations and summaries | service-order | Gateway integration T02–T13 | Pending | NOT TESTED |
| §6 | POST /api/admin/orders/{id}/dispatch • Admin; order operations and summaries | service-order | Gateway integration T02–T13 | Pending | NOT TESTED |
| §6 | GET /api/admin/summary • Admin; order operations and summaries | service-order | Gateway integration T02–T13 | Pending | NOT TESTED |
| §6 | POST /api/chat/customer • Customer/public knowledge or admin-specific tools as authorized | service-assistant | Gateway integration T02–T13 | Pending | NOT TESTED |
| §6 | POST /api/chat/admin • Customer/public knowledge or admin-specific tools as authorized | service-assistant | Gateway integration T02–T13 | Pending | NOT TESTED |
| §6 | GET /api/demo/lb • Admin, demo profile only; instance-port and controlled fallback evidence | service-order | Gateway integration T02–T13 | Pending | NOT TESTED |
| §6 | GET /api/demo/protection • Admin, demo profile only; instance-port and controlled fallback evidence | service-order | Gateway integration T02–T13 | Pending | NOT TESTED |
| §7 | Product comparison | service-assistant | T12–T13 and review | Pending | NOT TESTED |
| §7 | Shopping policies | service-assistant | T12–T13 and review | Pending | NOT TESTED |
| §7 | Own order status | service-assistant | T12–T13 and review | Pending | NOT TESTED |
| §7 | Sales from queries | service-assistant | T12–T13 and review | Pending | NOT TESTED |
| §7 | Low stock | service-assistant | T12–T13 and review | Pending | NOT TESTED |
| §7 | Bilingual draft for review | service-assistant | T12–T13 and review | Pending | NOT TESTED |
| §7 | Versioned public and admin FAQ | service-assistant | T12–T13 and review | Pending | NOT TESTED |
| §7 | Indexed keywords | service-assistant | T12–T13 and review | Pending | NOT TESTED |
| §7 | Allowlisted reads | service-assistant | T12–T13 and review | Pending | NOT TESTED |
| §7 | Minimal model input | service-assistant | T12–T13 and review | Pending | NOT TESTED |
| §7 | Sources and observation time | service-assistant | T12–T13 and review | Pending | NOT TESTED |
| §7 | Selected language and translation actions | service-assistant | T12–T13 and review | Pending | NOT TESTED |
| §7 | Stable IDs, amounts and status | service-assistant | T12–T13 and review | Pending | NOT TESTED |
| §7 | Reviewed catalogue and labelled drafts | service-assistant | T12–T13 and review | Pending | NOT TESTED |
| §7 | Server role and ownership | service-assistant | T12–T13 and review | Pending | NOT TESTED |
| §7 | Untrusted knowledge and questions | service-assistant | T12–T13 and review | Pending | NOT TESTED |
| §7 | Sensitive data excluded | service-assistant | T12–T13 and review | Pending | NOT TESTED |
| §7 | Read only | service-assistant | T12–T13 and review | Pending | NOT TESTED |
| §7 | Input, tool, token and time budgets | service-assistant | T12–T13 and review | Pending | NOT TESTED |
| §7 | Rate limiting | service-assistant | T12–T13 and review | Pending | NOT TESTED |
| §7 | Redacted logs | service-assistant | T12–T13 and review | Pending | NOT TESTED |
| §7 | Missing evidence | service-assistant | T12–T13 and review | Pending | NOT TESTED |
| §7 | FAQ fallback independent of checkout | service-assistant | T12–T13 and review | Pending | NOT TESTED |
| §7 | Mock tests and live provider | service-assistant | T12–T13 and review | Pending | NOT TESTED |