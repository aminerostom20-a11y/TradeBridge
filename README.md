# TradeBridge
Architecture-Based Software Development
mohamed amine rostom, 231091010

TradeBridge is a bilingual office supply store. Customers can buy study supplies in English or Simplified Chinese. Store staff maintain the catalogue and dispatch paid orders. The assistant reads permitted records and cannot change them. Prices use CNY. The store simulates payments and shipping.

[Watch the 7:50 project walkthrough](07_DEMONSTRATION/TradeBridge.mp4) · [Download the bilingual subtitles](07_DEMONSTRATION/TradeBridge.en-zh.srt)

## Storefront update · 15 December 2026

Drag or swipe the featured photo, use the arrows, or let it advance automatically. Select the photo to open the product. The pause button remembers the setting on this browser. System reduced motion disables continuous effects by default. Move the pointer over a product for a closer look. The New arrivals page shows 16 additions. Saved items are stored separately for each account in this browser. Administrators can search Customers by name or ID and include benchmark accounts when needed.

For a running demo with the sample stock, run these checks from the repository. Browser tests use Playwright Chromium. The optional order test creates and cancels one order for the first new customer and requires an empty cart.

```powershell
. ./scripts/env.ps1
node front-end/store-test.mjs
node front-end/motion-test.mjs
node scripts/collection.mjs --order
```

## Run on Windows 11

Start Docker Desktop with Linux containers. Use PowerShell in the 01_SOURCE_CODE/tradebridge directory. Temurin 17 must be the first javac on PATH. The build needs Git, Node.js with npm, curl.exe and internet access for the initial dependency and image downloads. Maven Wrapper downloads Maven 3.9.9. Leave room for Docker, seven JVMs, Chromium and Node.

```powershell
powershell.exe -NoProfile -ExecutionPolicy Bypass -File .\scripts\start-all.ps1
```

Open [the store](http://127.0.0.1:5173). Sign in with a fictional account in 00_PROJECT_DOCUMENTS/Demo-credentials.txt, two directories above this README. Amira and Leo are customers. Admin manages the shop. Use separate browser tabs or private windows for different accounts. Credentials are local demo data. The source includes only BCrypt hashes.

The launcher waits for Nacos, Redis, H2 and the first user replica before starting the second user replica. It checks all business services, the gateway and Vite. It creates project-specific random keys under .runtime and passes them to services as environment variables. It reads the model key from the existing process environment. The initial build can take several minutes.

```powershell
.\scripts\smoke-check.ps1
.\scripts\stop-all.ps1
.\scripts\start-all.ps1 -SkipBuild
```

SkipBuild reuses local JARs and installed npm packages after a full build. Stop closes only recorded project processes with matching start times. Docker remains running so the existing registry stays available. Data survives a restart. To archive demo data and restore the original fixtures, run these commands from the repository.

```powershell
.\scripts\reset-data.ps1 -Demo
.\scripts\start-all.ps1 -SkipBuild
```

The reset takes the application offline and archives its databases under .runtime/db-<timestamp>. Retain the associated local .key files for those archives. It only clears the TradeBridge catalogue namespace in Redis. A fresh database creates 12 fictional customers, an administrator, 12 addresses, 30 bilingual product records and five policy records. Product 6 starts with one unit, 7 is sold out and 14 is hidden. Orders start empty. Listings have demonstration prices.

## Versions and ports

| Component | Version tested | Local port |
|---|---|---|
| Windows, Java, Maven | Windows 11, Temurin 17.0.21.1, Maven 3.9.9 | Build tools |
| Spring Boot, Cloud, Alibaba | 3.0.2, 2022.0.0, 2022.0.0.0 | Application |
| User (same JAR twice) | JWT 0.11.5 and BCrypt | 8071 and 8072 |
| Product | Spring Cache and Redis 7.4.12 | 8081, Redis 6379 |
| Order | OpenFeign, LoadBalancer, Sentinel 1.8.6 | 8091 |
| Assistant | Java HTTP client, Gemini | 8092 |
| Spring Cloud Gateway | Cloud 2022.0.0 | 7000 |
| Nacos | Client and server 2.2.1 | 8848, 9848, 9849 |
| H2 TCP | 2.1.214 in MySQL mode, MyBatis-Plus 3.5.7 | 9092 |
| Front end | Node 26.15.0, npm 11.21.3, Vite 5.4.21, Vue 3.5.22 | 5173 |

Docker engine 29.10.1 ran the Linux images. Java services and Vite run on Windows. Front-end versions are pinned in front-end/package-lock.json. Each Maven module includes a dependency-tree.txt. No separate Sentinel dashboard is necessary. Its optional port 8858 remains free.

## User journeys

Open /login or /register. Choose a product, add it to the cart and review /checkout. New customers create a delivery address under /profile. Order creation returns the customer, line prices and total from the server. Pay on the detail page. In the admin window open /admin/orders and dispatch the paid order. In /orders, refresh and confirm receipt. A separate unpaid order can be cancelled to check stock release. The language selector preserves the cart and currency and stores the preference locally.

The /admin overview calculates paid revenue and lists items with five units or fewer. Under /admin/catalogue edit both translations, confirm stock changes and remove items from sale. A product already purchased remains in its historical order snapshot. Product photos and source licences are in front-end/public/assets.

## Service demonstrations

Open /admin/services in an administrator session. The access check makes an anonymous gateway request and displays 401. Send requests to observe the two serving user ports. Simulate failures to see Sentinel fallback, blocking and the open circuit. Check recovery after five seconds. Read a product twice and compare counters. The first read may already be cached. Change stock or wait 60 seconds to force a fresh miss. The checkout rule accepts 24 requests per second. The panel uses a separate two-request demonstration rule. The governance script exercises the checkout block handler with invalid quantities to avoid sales.

Open the Nacos console at http://127.0.0.1:8848/nacos. Inspect Services for both user replicas. In Configuration Management open group TRADEBRIDGE, Data ID tradebridge.properties. Edit store.notice or checkout.maxItems, publish, and use Refresh on the service page. Compare the same server start time before and after. Restore the text in infra/tradebridge.properties. The config profile imports this record. Set checkout.expirySeconds before creating an order to shorten the 1800-second payment period. Scheduled recovery checks every 1.5 seconds.

The default profiles are demo and config. The demo profile enables restricted diagnostic routes, customer test interruption and the admin fallback simulation. Set TB_PROFILES=config before launch to disable those controls. TB_CACHE defaults to redis. Set TB_CACHE=simple to select the in-process Spring cache. The Redis mode was used for verification.

## Assistant

The Gemini adapter queries the model list and prefers gemini-3.1-flash-lite. Set GEMINI_MODEL before launch to choose another available text model. To configure a new machine, run the following with your own key, open a new terminal, restart Codex and restart the services.

```powershell
setx GEMINI_API_KEY "YOUR_OWN_KEY"
```

No key belongs in this repository or Vite. Without a key the panel identifies FAQ-only mode. Timeouts fall back to matching public or admin policies. Rate limits trigger one delayed retry and a cooldown. The chat service limits questions to 500 characters, two business reads, 600 model tokens and five requests per second. It retains session IDs and source references without storing chat text. Catalogues and policies have reviewed language fields. Model drafts need human review.

## Verification

Run on fresh demo data. Tests create fictional orders and benchmark accounts, exercise the live model when configured and temporarily change the project Nacos settings. Use a disposable demo session. The recording and slides refer to evidence under 04_TESTING_AND_VERIFICATION and 05_SCREENSHOTS_AND_EVIDENCE. The course reference supplied the service pattern. TradeBridge adds the reservation workflow, bilingual application, scoped chat tools, instrumentation and acceptance harness.

```powershell
.\mvnw.cmd -B -ntp clean package
cd front-end
npm.cmd ci
npm.cmd run build
cd ..
. .\scripts\env.ps1
node front-end/node_modules/playwright/cli.js install chromium --only-shell
.\scripts\qa.ps1
```

Build commands are for a stopped stack. Start the application before qa.ps1. The launcher performs both builds automatically. Run the suite from the delivered Git checkout so it can identify the commit. See [the API list](docs/API.md), [diagrams](docs/Design.md), [requirements](docs/Requirements.md), [acceptance results](docs/Test-report.md), [evidence](docs/Evidence.md) and [change history](docs/Changes.md). Use front-end/extra.mjs after QA for supplementary bilingual checkout, order translation and assistant checks. It expects an existing Amira order.

Run smoke-check.ps1 in a second terminal once the storefront is ready. When capturing the launcher output, a parent terminal can remain attached to live child processes. Keep that window open until you stop the stack. Use separate browser sessions to keep both account and locale choices independent.

## Demonstration files

The walkthrough follows Mina Chen through a purchase and cancellation. Jump to 02:30 for service controls, 04:49 for language and chat, or 06:10 for the code. The video has English and Simplified Chinese captions and no audio. The recorded walkthrough reads the existing evidence logs. To repeat capture in a disposable copy, run the full suite on fresh demo data, use the local Chromium installation described above, then run `node front-end/record.mjs` from the repository root. The script reads the Nacos service list from the supplied evidence and uses Mina Chen’s empty demo cart. It creates two simulated orders and temporarily changes the project checkout limit. It writes new screenshots to .runtime/shots, the raw capture to .runtime/screen.webm and timing information to .runtime/cues.jsonl and .runtime/trim. The delivered MP4 adds bilingual captions, a separate successful draft response and a return to the homepage.

## Troubleshooting

If a port is busy, identify its owner with Get-NetTCPConnection before starting another process. Check the matching .runtime/<port>.log and .err and run smoke-check.ps1. The first Vite navigation may wait for dependency optimization. A stale login requires signing in again. Send JWT only in the Authorization header. Browser calls must originate from localhost or 127.0.0.1 on 5173. For missing configuration check the config profile and exact Nacos group. Keep the original 2.2.1 registry and its local identity settings. If a listed Gemini model returns 404, select another supported model and restart. A 429 means provider capacity is limited.
