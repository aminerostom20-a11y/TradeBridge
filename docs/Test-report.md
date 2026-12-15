# TradeBridge acceptance test report

**15 December 2026 · Mohamed Amine Rostom · 231091010**

The integration baseline is Git `5b3321c287806fa937af6e279d4b5fdf88c77965`. The fresh checkout uses `2bc9a22cf7651f7ec32d346c0a6363ae727c250d`, which adds documentation, presentation capture and browser checks. Application code, dependency locks and the launcher are identical. Times ending in Z are UTC. Local timestamps use China Standard Time (UTC+8).

## Storefront verification

The 15 December demonstration completed one CNY 69 order and cancelled another. The final production build passed. Chromium checked the homepage, New arrivals and the Orbit product page in both languages at 375 and 1440 pixels. All 12 combinations showed zero horizontal overflow and zero broken images. The motion test covered touch input, automatic rotation, pause persistence and reduced motion.

Storefront.txt covers the catalogue expansion and customer directory. Interface-checks.txt records the browser checks. Media-checks.txt identifies the filmed orders. The integration results below retain their original test dates and revisions.

## Results

| Test | Status | What was observed | Primary evidence |
|---|---|---|---|
| T01 | PASS | Four services and the gateway registered. User answered on 8071 and 8072. | services.txt, Nacos.png |
| T02 | PASS | Two headphones at CNY 329 gave CNY 658. The stored history ran from PENDING through CREATED, PAID and SHIPPED to COMPLETED. User and Product responded on one trace. | business.txt, order-traces.txt |
| T03 | PASS | Zero, negative, inactive, missing, sold-out and foreign-address cases were refused. For the last unit one checkout returned 200 and one returned 409. | business.txt |
| T04 | PASS | Identical retries reused the order. Changed payloads conflicted. Repeated payment and cancellation had one effect. Payment versus cancel yielded one 200 and one 409. Expiry released inventory. | business.txt, governance.txt |
| T05 | PASS | A controlled interruption reduced stock from 25 to 24. Recovery restored 25 and left FAILED with recovery false. | business.txt, order-traces.txt, recovery-state.txt |
| T06 | PASS | Browser API calls used port 7000. OPTIONS returned 200, missing login 401, wrong role 403 and a foreign order 404. Token expiry was checked in the JWT implementation. The test did not wait eight hours for expiry. | governance.txt, qa.txt, Support.authenticate |
| T07 | PASS | Eight discovery calls included both 8071 and 8072. No alternating sequence is assumed. | governance.txt, balance.png |
| T08 | PASS | A 36-request burst reached the checkout block handler 12 times. The separate failure probe showed fallback, blocking, an open circuit and recovery after 5.5 seconds. | governance.txt, sentinel-open.png, sentinel-recovery.png |
| T09 | PASS | After invalidation, two reads changed misses from 8 to 9 and hits from 13 to 14. An edit refreshed stock in both languages. | governance.txt, redis.png |
| T10 | PASS | The live limit changed from 40 to 3 and expiry from 1,800 to 3 seconds. Start time stayed 1797230754264. The script restored the original configuration. | governance.txt |
| T11 | PASS | Both language journeys reached confirmed receipt. Cart count and locale survived reload. Browser checks covered success, validation, empty, access denied, delayed loading and failed network requests. No sampled page overflow or uncaught JS errors were reported. | qa.txt, extra.txt, cart-switch.png |
| T12 | PASS | Six model calls returned product, sales, own-order, low-stock, draft and policy sources. The translated order retained its ID and CNY 69.00. | assistant.txt, extra.txt, chat-*.png |
| T13 | PASS | The server refused another customer's order and restricted sales queries. Unsupported topics reported missing evidence. A simulated timeout allowed only a labelled FAQ response. | assistant.txt, assistant-junit.txt, chat-denied.png, chat-fallback.png |
| T14 | NOT TESTED | Local build, automatic initialization, startup and smoke checks are documented separately. An independent second operator has yet to repeat them. | reproduction.log, clean-checkout.log, clean-seed.txt |

## How to check two orders

Search order-traces.txt for `71936ed5-aff7-4041-b914-21032464cd4e`. Order 625efd99-81e2-49f5-97b0-633a44ac22bc reached User in 117 ms and Product in 93 ms. The checkout response and final state history appear in business.txt.

For the fault test search for `0e0706aa-2c18-460e-839e-697a417b6ad1`. At 14:47:05.851 an interruption followed reservation. At 14:47:18.934 the scheduler logged HELD → RELEASED. The recovery endpoint returned FAILED for the same order and trace 4209e02b-43f2-4344-8498-ffd96ec964d0. No release remained outstanding.

## Local engineering measurements

| Measurement | Observed | Method |
|---|---:|---|
| Checkout p95 | 698.10 ms | Nearest rank, 19th of 20 sorted elapsed times. Twenty distinct authenticated customers submitted one order each concurrently. All returned 200. |
| Order detail mean | 25.21 ms | Twenty subsequent sequential GET requests through the gateway. The test cancelled each unpaid order and checked stock restoration. |
| Fallback | 113.46 ms | First controlled failed probe measured at the gateway client. |
| Cache miss and hit | 20.98 and 18.16 ms | One invalidated read and one repeat read, with Redis counter changes. |

The gateway client measured end-to-end time with Node performance.now(). The observations come from one Windows PC and include local network and serialization costs. The sample is too small to estimate production capacity or a typical improvement from caching. The brief specifies no latency threshold. Raw observations are in measure.txt and governance.txt.

## Reproduction and limits

For the baseline only, a clean Git clone built the Maven modules and Vue bundle and passed the launcher checks. Before shutdown the separate fixture check confirmed three working logins, two addresses, 14 products with the expected edge cases and zero orders. A duplicated fixture check launched by the capture shell after shutdown could no longer connect. Evidence.md records this sequence. The original store was then restarted and retained 28 visible orders.

Run the launcher and tests from the source README. Preserve the existing evidence first because qa.ps1 writes files with the same names. Use the supplied reset command on a disposable demonstration copy before a full suite. The application tests use real H2, Redis, Nacos and service processes. The JUnit test uses a deterministic model substitute. Live provider responses vary with quota, availability and model changes. The failure simulation tests the fallback path without disconnecting the network.

Browser automation covered Chromium at 375 and 1440 CSS pixels. The checks sampled state transitions across views. They do not establish every device, browser or error combination. The recording and screenshots span several demo sessions, so totals vary by point in the demonstration. The application runs locally with demo profiles. Real payments, live shipping and production deployment are outside this scope.

To close T14, have another operator extract the complete delivery on a prepared Windows machine, follow only README.md, run the smoke command, sign in and check the seeded inventory. Record date, Git revision, command output and whether any edits were needed. Mark T14 PASS only after an independent run succeeds.
