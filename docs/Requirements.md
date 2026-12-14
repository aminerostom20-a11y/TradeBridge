# TradeBridge requirements and evidence

**mohamed amine rostom · 231091010 · 14 December 2026**

The revised scope defines the 40 course checks, 14 acceptance tests and detailed transaction, UI, API and assistant rules. S1 refers to the bilingual course brief. Source paths start in 01_SOURCE_CODE/tradebridge. Look up logs in 04_TESTING_AND_VERIFICATION, images in 05_SCREENSHOTS_AND_EVIDENCE, slides in 06_PRESENTATION and timecodes in 07_DEMONSTRATION.

PASS records a demonstrated result or a direct file review for design and documentation rules. Samples and untested variants are listed in Test-report.md. T14 includes an independent operator and remains NOT TESTED as a whole. R33 follows the explicit placeholder instruction. Replace [CLASS] before submission. R38 covers the presence of the assessment materials. Only the instructor can assess their quality.

## Course requirements

| Source | Requirement | Implementation | Verification | Evidence | Status |
|---|---|---|---|---|---|
| R01 S1 §1, §3.1 | Real distributed system, not only CRUD | service-order | §2, §5; T02 | business.txt + order-traces.txt + complete-en.png | PASS |
| R02 S1 §3.2 | Core collaboration of at least two services | service-order | §4–5; T02 | order-traces.txt (User and Product) | PASS |
| R03 S1 §3.2 | Real rules and state changes | service-product | §5; T03–T05 | business.txt + scripts/business.mjs + T04 and T05 | PASS |
| R04 S1 §3.2 | One aggregate from multiple services | service-order | §5; T02 | order-en.png + business.txt | PASS |
| R05 S1 §3.2 | At least three visible governance effects | api-gateway + service-order + service-product | §8, §10; T06–T10 | governance.txt + video 02:30–04:55 | PASS |
| R06 S1 §4.1 | Vue or React | front-end/src | §3; Vue 3 build and T11 | reproduction.log + package-lock.json | PASS |
| R07 S1 §4.1 | Component structure and at least two views | front-end/src | §3; multiple customer/admin views, T11 | main.ts + qa.txt | PASS |
| R08 S1 §4.1 | HTTP through gateway, show aggregate data | front-end/src | §3–6; T02, T06 | store.ts + qa.txt + order-zh-CN.png | PASS |
| R09 S1 §4.1 | Forms, feedback, refresh, loading/error | front-end/src | §3; T11 | qa.txt + loading.png + network-error.png | PASS |
| R10 S1 §4.2 | Spring Boot plus Spring Cloud | pom.xml | §4; build and dependency evidence | pom.xml + reproduction.log | PASS |
| R11 S1 §4.2, §6.1 | Three business services plus common module | pom.xml | §4; three core plus assistant, T01 | services.txt + Nacos.png | PASS |
| R12 S1 §4.2, §6.1 | Provider/consumer separation and gateway | Design.md | §4; architecture and T02 | Design.md + order-traces.txt | PASS |
| R13 S1 §6.2 | All business services in Nacos | infra | §4, §8; T01 | services.txt + Nacos.png | PASS |
| R14 S1 §4.2, §6.2 | Feign/RestTemplate and at least two remote calls | service-order | §4–5; UserClient and ProductClient trace, T02 | order-traces.txt (T02 trace) | PASS |
| R15 S1 §6.2 | Two provider instances and port-hit evidence | service-user | §4, §8; T07 | governance.txt + balance.png | PASS |
| R16 S1 §4.2, §6.2 | Spring Cloud Gateway, unified routing/auth | api-gateway | §4, §6; T06 | governance.txt + gateway.png + Routes.verify | PASS |
| R17 S1 §6.2 | Sentinel rules on endpoint and fallback | service-order | §8; T08 | governance.txt + sentinel-open.png + sentinel-recovery.png | PASS |
| R18 S1 §6.2 | Query cache with visible hit explanation | service-product | §8; T09 | governance.txt + redis.png | PASS |
| R19 S1 §6.2 advanced | Dynamic Nacos Config setting | service-order | §4, §8; T10 | governance.txt + config-before.png + config-live.png | PASS |
| R20 S1 §6.2 | Login token issuance/protected validation | service-user | §6; T06 | UserController.login + governance.txt | PASS |
| R21 S1 §4.3 recommendation | Course-compatible versions | pom.xml | §4, §9 version and dependency review | README.md + module dependency trees | PASS |
| R22 S1 §4.3 recommendation | H2 MySQL mode and MyBatis-Plus | service-user + service-*/src/main/resources | §4–5 schema and startup evidence | reproduction.log + H2 schemas + Accounts in Account.java | PASS |
| R23 S1 §6.3 | Request→calls→rules→persistence→aggregate, repeatable | service-order | §5, §8–9; T02–T05 | business.txt + order-traces.txt | PASS |
| R24 S1 §7.1 | Runnable complete frontend/backend and builds | scripts | Local clean checkout and launch. Independent reproduction tracked in T14 | clean-checkout.log + reproduction.log | PASS |
| R25 S1 §7.1 | README exact environment and startup order | README.md | Local clean checkout and launch. Independent reproduction tracked in T14 | README.md + clean-checkout.log | PASS |
| R26 S1 §7.1 | README endpoint list and demo paths | API.md | §6, §9–10; reproduction review | README.md + API.md + Narration.md | PASS |
| R27 S1 §7.1 | DB initialization and easy reproduction | scripts | Local clean checkout and launch. Independent reproduction tracked in T14 | clean-checkout.log + scripts/reset-data.ps1 | PASS |
| R28 S1 §7.2 | Real recording; recommended 5–8 minutes | 07_DEMONSTRATION | §10; target 7:50 | TradeBridge.mp4 + Media-checks.txt | PASS |
| R29 S1 §7.2 | Startup and Nacos registered instances in video | 07_DEMONSTRATION | §10 first segment; T01 | 00:20–00:40 + Nacos.png | PASS |
| R30 S1 §7.2 | Login through complete business flow in UI | 07_DEMONSTRATION | §10 second segment; T02 | 00:40–02:22 + cancelled.png | PASS |
| R31 S1 §7.2 | At least three governance effects in video | 07_DEMONSTRATION | §10 third segment; T06–T10 | 02:30–04:55 + governance.txt | PASS |
| R32 S1 §7.2 | Core classes/methods code walkthrough | 07_DEMONSTRATION | §5, §10; align to final source | 06:10–07:20 + Narration.md | PASS |
| R33 S1 §7.3 | 10–12-slide recommendation and title/background | 06_PRESENTATION | §10; slides 1–3 of 12 | Slides 1–3, [CLASS] reserved by brief | PASS |
| R34 S1 §7.3 | Architecture, decomposition, technologies/versions | 06_PRESENTATION | §10; slides 4–6 | Slides 4–6 + dependency trees | PASS |
| R35 S1 §7.3 | Core flow/code and governance results | 06_PRESENTATION | §10; slides 7–9 | Slides 7–9 + T02–T10 | PASS |
| R36 S1 §7.3 | Problems, summary/contributions, API/run appendix | 06_PRESENTATION | §10; slides 10–12 | Slides 10–12 + Changes.md | PASS |
| R37 S1 §8 | Six implementation milestones | Changes.md | §9; gate deliverables | Changes.md + git log | PASS |
| R38 S1 §9 | Business completeness, architecture, front-end quality, code quality, recording and slides | 04_TESTING_AND_VERIFICATION | §2–10; functional tests and deliverable review | Test-report.md + Evidence.md + Media-checks.txt | PASS |
| R39 S1 §10 | OPTIONS/CORS, header JWT, path scope, version/config pitfalls | api-gateway | §4, §6, §8–9; T06, T10 | Routes.java + governance.txt + dependency trees | PASS |
| R40 S1 §1, §7, §11 | Consistent code/video/PPT and use of reference context | README.md | §9–10; commit-linked evidence and attribution | Design.md + Narration.md + Test-report.md | PASS |

## Acceptance tests

| Source | Requirement | Implementation | Verification | Evidence | Status |
|---|---|---|---|---|---|
| T01 §8 | Startup and Nacos | infra | All four business services visible; user has two healthy instances | services.txt + Nacos.png | PASS |
| T02 §8 | Complete core transaction | service-order | Login, create, mock-pay, dispatch, receive; aggregate UI plus trace shows user/product remote calls and stored states | business.txt + order-traces.txt + complete-en.png | PASS |
| T03 §8 | Validation and concurrency | service-product | Zero/negative quantity, inactive or missing product, insufficient stock rejected; two buyers compete for stock 1 and at most one succeeds | business.txt + scripts/business.mjs | PASS |
| T04 §8 | Idempotency and lifecycle | service-order | Duplicate checkout/payment does not duplicate effect; invalid transitions rejected; cancel/expiry releases stock once | business.txt + governance.txt (expiry) | PASS |
| T05 §8 | Partial failure recovery | service-order | Inject failure after reservation; reconciler restores consistency with logs and final stock/order state | business.txt + order-traces.txt + recovery-state.txt | PASS |
| T06 §8 | Gateway, JWT and CORS | api-gateway | UI requests show port 7000; OPTIONS passes; missing/expired JWT gives 401; customer admin-access gives 403; customer B cannot read A's order | governance.txt + gateway.png + Routes.verify | PASS |
| T07 §8 | Load balancing | service-user | Repeated demo calls via order service hit user ports 8071 and 8072; show distinct instance IDs, not an assumed strict alternating sequence | governance.txt + balance.png | PASS |
| T08 §8 | Sentinel | service-order | Saved checkout flow rule triggers blockHandler; controlled dependency failures open circuit and trigger fallback; show recovery after window | governance.txt + sentinel-open.png + sentinel-recovery.png | PASS |
| T09 §8 | Cache | service-product | Same catalog query: first miss then hit with query counter/log evidence; admin edit invalidates cache and next query returns new value | governance.txt + redis.png | PASS |
| T10 §8 | Nacos Config | service-order | Change store.notice or checkout.maxItems; refreshed value/rule appears without restarting service, with before/after evidence | governance.txt + config-before.png + config-live.png | PASS |
| T11 §8 | Front end and translation | front-end/src | All §3 views/states work in both languages; preference and cart persist through language switch | qa.txt + extra.txt + Evidence.md | PASS |
| T12 §8 | AI utility and grounding | service-assistant | Product/FAQ and own-order answer for customer; low-stock/sales answer and bilingual draft for admin; displayed sources agree with seeded data | assistant.txt + chat-customer.png + chat-admin.png + chat-draft.png | PASS |
| T13 §8 | AI isolation and failure | service-assistant | Cross-customer/admin-data requests denied regardless of prompt language; missing evidence disclosed; provider timeout gives labeled fallback | assistant-junit.txt + assistant.txt + chat-denied.png + chat-fallback.png | PASS |
| T14 §8 | Clean reproduction | scripts | Documented script builds/starts the system, initializes data, runs smoke checks; second person reproduces without author edits | clean-checkout.log + clean-seed.txt (local PASS, second operator outstanding) | NOT TESTED |

## Order rules

| Source | Requirement | Implementation | Verification | Evidence | Status |
|---|---|---|---|---|---|
| §5.1 | The gateway validates the JWT and forwards the request with a trace ID. Sentinel applies the checkout rule. Invalid/expired credentials return 401; forbidden roles return 403. | api-gateway + service-order | T02–T06 | Routes.java + governance.txt | PASS |
| §5.2 | OrderService first checks the customer-scoped idempotency key and request hash. Repeating the same request returns its existing result; reusing the key with a different payload returns a conflict. It persists an internal PENDING order and calls UserClient to verify active user and address ownership. | service-order | T02–T06 | business.txt + OrderApplicationService.placeOrder | PASS |
| §5.3 | ProductClient retrieves authoritative product prices/status and atomically reserves all requested quantities using order ID as reservation key. ProductService checks positive quantities, active products and sufficient available stock. Client-submitted prices are ignored. | service-product | T02–T06 | business.txt + Catalogue.reserve | PASS |
| §5.4 | OrderService calculates line totals and total using decimal arithmetic, stores product/price/address snapshots, and changes the order to CREATED (unpaid). This flow calls both UserClient and ProductClient before returning the order. | service-order | T02–T06 | OrderStore.complete + order-traces.txt | PASS |
| §5.5 | Return one aggregate containing orderId, status, customer summary, product summaries, quantity, unit price, line totals, total, currency and traceId. The Vue order detail displays the returned aggregate immediately. | service-order | T02–T06 | order-en.png + order-zh-CN.png | PASS |
| §5.6 | Simulated payment moves CREATED to PAID. Admin dispatch moves PAID to SHIPPED; owner confirmation moves SHIPPED to COMPLETED. Customer cancellation or configured unpaid expiry moves CREATED to CANCELLED and releases reserved stock once. | service-order | T02–T06 | business.txt + governance.txt + cancelled.png | PASS |

## Views and states

| Source | Requirement | Implementation | Verification | Evidence | Status |
|---|---|---|---|---|---|
| §3 Login/register | Form validation, loading, incorrect-credential feedback, safe redirect after login | front-end/src | T11 at 375 and 1440 | login.png + incorrect-login.png + register-validation.png | PASS |
| §3 Catalog and product detail | Search/category filter, pagination, bilingual descriptions, stock indication and empty results | front-end/src | T11 at 375 and 1440 | catalog-en.png + product-zh-CN.png + empty-en.png | PASS |
| §3 Cart and checkout | Quantity updates, address selection, server-confirmed totals, duplicate-submit protection, insufficient-stock feedback | front-end/src | T11 at 375 and 1440 | cart-switch.png + checkout-en.png + business.txt | PASS |
| §3 Order list and detail | Refresh, aggregate customer/product/order display, eligible state actions, simulated payment label | front-end/src | T11 at 375 and 1440 | history-en.png + complete-zh-CN.png | PASS |
| §3 Admin dashboard/catalog/orders | Validated forms, confirmed stock edits, paid-order dispatch, list refresh and unauthorized-state feedback | front-end/src | T11 at 375 and 1440 | inventory-en.png + dispatch-zh-CN.png + extended.txt | PASS |
| §3 Customer/admin chat panels | Role-specific prompts, bilingual replies, source labels, loading/retry/unavailable states | front-end/src | T11 at 375 and 1440 | extra.txt + chat-customer.png + chat-admin.png + chat-fallback.png | PASS |
| §3 UI | loading | front-end/src | T11 browser state | loading.png | PASS |
| §3 UI | success | front-end/src | T11 browser state | complete-en.png | PASS |
| §3 UI | empty | front-end/src | T11 browser state | empty-zh-CN.png | PASS |
| §3 UI | validation error | front-end/src | T11 browser state | register-validation.png | PASS |
| §3 UI | unauthorized | front-end/src | T11 browser state | unauthorized.png | PASS |
| §3 UI | network failure | front-end/src | T11 browser state | network-error.png | PASS |

## API operations

| Source | Requirement | Implementation | Verification | Evidence | Status |
|---|---|---|---|---|---|
| §6 | POST /api/auth/register • Public; customer creation and token issuance | service-user | API.md + gateway transaction or UI run | measure.txt + scripts/measure.mjs | PASS |
| §6 | POST /api/auth/login • Public; customer creation and token issuance | service-user | API.md + gateway transaction or UI run | business.txt + qa.txt | PASS |
| §6 | GET /api/products • Public; catalog/detail; locale parameter | service-product | API.md + gateway transaction or UI run | qa.txt + governance.txt | PASS |
| §6 | GET /api/products/{id} • Public; catalog/detail; locale parameter | service-product | API.md + gateway transaction or UI run | qa.txt + governance.txt | PASS |
| §6 | GET /api/me • Customer; own profile/address only | service-user | API.md + gateway transaction or UI run | extended.txt | PASS |
| §6 | PUT /api/me • Customer; own profile/address only | service-user | API.md + gateway transaction or UI run | extended.txt | PASS |
| §6 | GET /api/me/addresses • Customer; own profile/address only | service-user | API.md + gateway transaction or UI run | extended.txt | PASS |
| §6 | POST /api/me/addresses • Customer; own profile/address only | service-user | API.md + gateway transaction or UI run | measure.txt + scripts/measure.mjs | PASS |
| §6 | PUT /api/me/addresses • Customer; own profile/address only | service-user | API.md + gateway transaction or UI run | extended.txt | PASS |
| §6 | GET /api/cart/items • Customer; own cart | service-order | API.md + gateway transaction or UI run | qa.txt + cart-en.png | PASS |
| §6 | PUT /api/cart/items • Customer; own cart | service-order | API.md + gateway transaction or UI run | extended.txt | PASS |
| §6 | DELETE /api/cart/items • Customer; own cart | service-order | API.md + gateway transaction or UI run | extended.txt | PASS |
| §6 | POST /api/orders • Customer; create or query own aggregate orders | service-order | API.md + gateway transaction or UI run | business.txt + qa.txt + governance.txt | PASS |
| §6 | GET /api/orders • Customer; create or query own aggregate orders | service-order | API.md + gateway transaction or UI run | business.txt + qa.txt + governance.txt | PASS |
| §6 | GET /api/orders/{id} • Customer; create or query own aggregate orders | service-order | API.md + gateway transaction or UI run | business.txt + qa.txt + governance.txt | PASS |
| §6 | POST /api/orders/{id}/mock-payment • Owner; enforce state and idempotency | service-order | API.md + gateway transaction or UI run | business.txt + qa.txt + governance.txt | PASS |
| §6 | POST /api/orders/{id}/cancel • Owner; enforce state and idempotency | service-order | API.md + gateway transaction or UI run | business.txt + qa.txt + governance.txt | PASS |
| §6 | POST /api/orders/{id}/confirm-receipt • Owner; enforce state and idempotency | service-order | API.md + gateway transaction or UI run | business.txt + qa.txt + governance.txt | PASS |
| §6 | POST /api/admin/products • Admin; validated catalog and stock updates | service-product | API.md + gateway transaction or UI run | extended.txt | PASS |
| §6 | PUT /api/admin/products • Admin; validated catalog and stock updates | service-product | API.md + gateway transaction or UI run | extended.txt | PASS |
| §6 | DELETE /api/admin/products • Admin; validated catalog and stock updates | service-product | API.md + gateway transaction or UI run | extended.txt | PASS |
| §6 | PUT /api/admin/stock/{id} • Admin; validated catalog and stock updates | service-product | API.md + gateway transaction or UI run | governance.txt | PASS |
| §6 | GET /api/admin/orders • Admin; order operations and summaries | service-order | API.md + gateway transaction or UI run | business.txt + qa.txt + governance.txt | PASS |
| §6 | POST /api/admin/orders/{id}/dispatch • Admin; order operations and summaries | service-order | API.md + gateway transaction or UI run | business.txt + qa.txt + governance.txt | PASS |
| §6 | GET /api/admin/summary • Admin; order operations and summaries | service-order | API.md + gateway transaction or UI run | extended.txt | PASS |
| §6 | POST /api/chat/customer • Customer/public knowledge or admin-specific tools as authorized | service-assistant | API.md + gateway transaction or UI run | assistant.txt | PASS |
| §6 | POST /api/chat/admin • Customer/public knowledge or admin-specific tools as authorized | service-assistant | API.md + gateway transaction or UI run | assistant.txt | PASS |
| §6 | GET /api/demo/lb • Admin, demo profile only; instance-port and controlled fallback evidence | service-order | API.md + gateway transaction or UI run | governance.txt | PASS |
| §6 | GET /api/demo/protection • Admin, demo profile only; instance-port and controlled fallback evidence | service-order | API.md + gateway transaction or UI run | governance.txt | PASS |

## Assistant rules

| Source | Requirement | Implementation | Verification | Evidence | Status |
|---|---|---|---|---|---|
| §7 | Product comparison | service-assistant | T12–T13 and review | assistant.txt + chat-customer.png | PASS |
| §7 | Shopping policies | service-assistant | T12–T13 and review | assistant.txt + chat-fallback.png | PASS |
| §7 | Own order status | service-assistant | T12–T13 and review | chat-order.png + extra.txt | PASS |
| §7 | Sales from queries | service-assistant | T12–T13 and review | chat-admin.png + OrderStore.summary | PASS |
| §7 | Low stock | service-assistant | T12–T13 and review | assistant.txt + Knowledge.lookup | PASS |
| §7 | Bilingual draft for review | service-assistant | T12–T13 and review | chat-draft.png | PASS |
| §7 | Versioned public and admin FAQ | service-assistant | T12–T13 and review | data.sql + Knowledge.faq | PASS |
| §7 | Indexed keywords | service-assistant | T12–T13 and review | schema.sql + Knowledge.faq | PASS |
| §7 | Allowlisted reads | service-assistant | T12–T13 and review | BusinessReads.java + assistant.txt | PASS |
| §7 | Minimal model input | service-assistant | T12–T13 and review | Gemini.java + Knowledge.java | PASS |
| §7 | Sources and observation time | service-assistant | T12–T13 and review | chat-inset.png | PASS |
| §7 | Selected language and translation actions | service-assistant | T12–T13 and review | extra.txt + shopper-chat-375-en.png | PASS |
| §7 | Stable IDs, amounts and status | service-assistant | T12–T13 and review | extra.txt + cart-switch.png | PASS |
| §7 | Reviewed catalogue and labelled drafts | service-assistant | T12–T13 and review | data.sql + chat-draft.png | PASS |
| §7 | Server role and ownership | service-assistant | T12–T13 and review | assistant.txt + chat-denied.png | PASS |
| §7 | Untrusted knowledge and questions | service-assistant | T12–T13 and review | Knowledge.lookup + Gemini.explain | PASS |
| §7 | Sensitive data excluded | service-assistant | T12–T13 and review | Gemini.java + ChatService.reply | PASS |
| §7 | Read only | service-assistant | T12–T13 and review | BusinessReads.java (GET only) | PASS |
| §7 | Input, tool, token and time budgets | service-assistant | T12–T13 and review | ChatService + Gemini + Knowledge | PASS |
| §7 | Rate limiting | service-assistant | T12–T13 and review | ChatService.protect + infra/sentinel.json | PASS |
| §7 | Redacted logs | service-assistant | T12–T13 and review | ChatService.java + Gemini.java + audit schema | PASS |
| §7 | Missing evidence | service-assistant | T12–T13 and review | assistant.txt (MISSING) | PASS |
| §7 | FAQ fallback independent of checkout | service-assistant | T12–T13 and review | assistant-junit.txt + chat-fallback.png | PASS |
| §7 | Mock tests and live provider | service-assistant | T12–T13 and review | assistant-junit.txt + assistant.txt | PASS |
