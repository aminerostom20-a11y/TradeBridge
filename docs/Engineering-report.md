# TradeBridge engineering report

**Mohamed Amine Rostom · 231091010**
Architecture-Based Software Development · 15 December 2026

TradeBridge runs locally as a bilingual office supply store. The primary acceptance run passed T01–T13. A second clean checkout on the same Windows PC built and started successfully. T14 still needs an independent operator. The presentation and recording are ready for review.

## 1. Implementation

One merchant sells study and office supplies to individual customers. A customer can buy several items, see server-confirmed prices, simulate payment and confirm delivery. Staff maintain the catalogue, dispatch paid orders and review sales. The order service coordinates account validation, stock reservation and the saved order. Customer and staff assistants have different read permissions.

The course example, mall-cloud, supplied the architectural pattern of separate providers, an order consumer and visible service governance. TradeBridge implements its own checkout contract, order snapshots, compensation, storefront, staff tools, bilingual data, assistant and test harness.

## 2. Architecture and responsibilities

| Component | Port | Responsibility |
|---|---|---|
| Vue 3 | 5173 | Customer and administrator browser application |
| Spring Cloud Gateway | 7000 | Route lookup, CORS preflight, bearer authentication and trace IDs |
| User | 8071, 8072 | Two replicas sharing accounts, hashed passwords and addresses |
| Product | 8081 | Catalogue, authoritative prices, inventory, holds and cache eviction |
| Order | 8091 | Cart, idempotency, order history, simulated payment, sales and recovery |
| Assistant | 8092 | Policy retrieval, permitted reads, Gemini calls and source references |
| Nacos | 8848, 9848, 9849 | Registration, discovery and live settings |
| Redis | 6379 | Product-detail cache by ID and language |
| H2 TCP | 9092 | Four logical databases, each owned by its service |

The common library supplies shared contracts and validation. The Java 17 build uses Spring Boot 3.0.2, Spring Cloud 2022.0.0 and Spring Cloud Alibaba 2022.0.0.0. The README records tested dependencies. See Design.md for the architecture and transaction sequence. Slide 4 shows the system visually.

## 3. Views and navigation

The homepage at / rotates through three featured products. Swipe or use the arrows to change products. Pausing persists in this browser. New arrivals at /new lists 16 additions. The heart saves a product to /saved for this account on this device. Search, sorting and the stock filter narrow the list. Each product page at /product/{id} also offers related products. The account routes are /login, /register and /profile. The purchasing routes are /cart, /checkout, /orders and /orders/{id}. Staff use /admin, /admin/catalogue, /admin/orders, /admin/customers and /admin/services. The floating assistant adapts to the active role. The server enforces access even when a user navigates directly to a protected page.

## 4. Interface and photographs

The catalogue uses local WebP images. The featured collection places product cutouts over a sage background with moving waves. The site respects reduced motion settings. Original links and licensing details are in front-end/public/assets/credits.txt. The application shows availability, item quantities, CNY totals and text status labels. The interface distinguishes unavailable data, denied access, validation errors, empty results and delayed loading. The evidence directory contains 138 PNG files, including a cropped chat panel used on slide 9.

## 5. English and Simplified Chinese

English is the default. The selector saves en or zh-CN locally. Vue I18n dictionaries cover controls and error codes. Product descriptions and FAQ entries have separate language fields. The interface formats dates and numbers for the chosen locale while preserving CNY. The automated journeys purchased in both languages, reloaded the cart and revisited staff pages. An order translation retained its ID, cancelled state and CNY 69.00.

## 6. Assistant

Live generation was verified with Gemini 3.1 Flash Lite. The model received selected evidence and a constrained task. Business services supplied facts such as sales figures, stock, order status and product prices. The UI displays those facts separately with a source and observation time. English and Chinese prompts covered catalogue comparison, cancellation policy, an owned order, sales, low stock and bilingual draft copy.

A customer could not access the administrator summary or another account’s order. The assistant exposes no order or stock write tool. A simulated timeout returned a labelled FAQ response. A deterministic test exercised both permission and failure paths. Model prose can vary. Review the displayed records before acting on it and review drafts before publication. Normal checkout makes no assistant call.

## 7. Data and initialization

Each service owns a file-backed H2 database in MySQL mode. This follows the detailed project specification and keeps the same accounts on both user instances. The course brief recommends an in-memory H2 setup. The project uses TCP persistence to support replica sharing and restart recovery.

Fresh data contains 12 fictional customers, an administrator, 12 addresses, 30 bilingual products across five categories, five policy entries and no orders. Product 6 has one unit, product 7 has none and product 14 is inactive. The initial catalogue shows 29 listings, including 28 in stock. The running store also retains test registrations and transactions. See 02_DATABASE_AND_SEED_DATA for copies of the SQL. Authoritative files are in the service modules.

## 8. Transaction verification

At 01:18 in the walkthrough, Mina Chen orders a Script fountain pen for CNY 69. An administrator dispatches it after simulated payment. Mina confirms receipt, then cancels a second order before paying. The team checked both final states in the order history.

T02 created an order for two pairs of headphones at CNY 329 each. The order service checked the request key, saved PENDING, validated the address through UserClient and obtained priced lines through ProductClient. Product reserved the units in a local database transaction. Order stored the snapshots and returned a CNY 658 aggregate. Simulated payment, admin dispatch and owner receipt completed the purchase.

Two buyers competing for one unit produced one successful checkout. Retrying the same request reused its result. Cancellation and automatic expiry released reserved stock. An injected interruption changed stock from 25 to 24 and the scheduled recovery restored 25. The interrupted order remained FAILED with no pending recovery. Test-report.md gives trace IDs and timestamps.

## 9. Governance verification

| Feature | Observed result |
|---|---|
| Gateway | OPTIONS succeeded. Missing credentials produced 401, the wrong role 403 and a foreign order 404. |
| Load balancing | Calls from Order reached both registered User ports. |
| Sentinel | 12 out of 36 synthetic submissions were blocked. A controlled dependency failed, the circuit opened and a later call succeeded. |
| Redis | The first request after invalidation missed, the second hit and an edit invalidated both language entries. |
| Nacos Config | The integration test changed the item limit from 40 to 3. The recording used 12. In both runs the process remained active and the original settings were restored. |

## 10. Test results

The recording and Interface-checks.txt cover the storefront introduced in 6d1e332. The final build removes unused homepage styles and translations. The integration baseline was 5b3321c287806fa937af6e279d4b5fdf88c77965. A clean checkout of that baseline used 2bc9a22. The final documentation commit is identified in 08_BACKUPS/Manifest.txt.

| Tests | Outcome |
|---|---|
| T01 | PASS for service startup and discovery |
| T02–T05 | PASS for purchase, validation, concurrent stock, retries, lifecycle and recovery |
| T06–T10 | PASS for the five service controls in section 9 |
| T11 | PASS for the bilingual user journeys and sampled layouts |
| T12–T13 | PASS for live model responses, evidence, permissions and fallback |
| T14 | NOT TESTED by a second operator. The local clean checkout passed. |

Twenty concurrent local checkout requests all returned 200. The nearest-rank p95 was 698.10 ms. Twenty sequential order reads averaged 25.21 ms. The first fallback took 113.46 ms. A single cold and warm cache pair measured 20.98 and 18.16 ms. These are local engineering measurements. Test-report.md gives methods and limitations.

## 11. Comparison with the course brief

The 40 course checklist entries have implementation or delivery evidence. Requirements.md maps them individually alongside the 14 acceptance tests and the detailed scope rules. The course brief and revised scope agree on the distributed workflow, observable governance, Vue interface and demonstration structure.

| Items | Basis for review |
|---|---|
| R01–R09 | Distributed workflow, real business rules, aggregate and Vue interface |
| R10–R23 | Service boundaries, course versions, two user instances, Feign and service controls |
| R24–R27 | Runnable source, build instructions, API reference, seed and local clean checkout |
| R28–R32 | 7:50 recording with startup evidence, Nacos, purchase, five controls and code walkthrough |
| R33–R36 | Twelve slides covering the storefront, architecture, tests, contributions and launch steps |
| R37–R40 | Milestones, implementation record, configuration checks, consistent source and evidence |

This review checks requirement coverage. It cannot predict a grade. Full independent acceptance remains open until T14 is completed.

## 12. Limitations

Only the development machine and Chromium were exercised. The clean checkout reused Docker services and dependency caches. A second operator, an entirely new machine, native PowerPoint playback and every device or error combination remain unverified. JWT expiry handling was reviewed in code. The integration run exercised missing credentials without an eight-hour wait. The provider timeout was simulated. Gemini needs network access, an available model and quota.

Payments and shipping are simulated. Use a private local demonstration environment. The local database setup, demonstration routes and development web server are intended for coursework. The npm installation warned about the pinned icon package’s deprecation. The tested build completed with that version.

## 13. Start and stop

Start Docker Desktop in Linux-container mode. Open Windows PowerShell in 01_SOURCE_CODE/tradebridge with JDK 17, Node.js, npm, Git and curl.exe available. Run the following once for a stopped installation.

~~~powershell
powershell.exe -NoProfile -ExecutionPolicy Bypass -File .\scripts\start-all.ps1
~~~

Wait for gateway ready and storefront ready. Open http://127.0.0.1:5173/. Use a second terminal for smoke-check.ps1 and stop-all.ps1. Keep the repository README open for restart, demo reset and troubleshooting. A new database initializes automatically.

## 14. Demonstration accounts

| Role | Email | Password location |
|---|---|---|
| Customer A | amira@tradebridge.test | Line 2 of Demo-credentials.txt |
| Customer B | leo@tradebridge.test | Line 3 |
| Administrator | admin@tradebridge.test | Line 4 |
| Mina Chen, recorded customer | See the demo account list | Line 5 |

The local demonstration passwords are in 00_PROJECT_DOCUMENTS/Demo-credentials.txt. The SQL contains BCrypt hashes. Keep that file separate from slides and screenshots. Never reuse these passwords elsewhere.

## 15. Model configuration

The development PC already supplied GEMINI_API_KEY. For another machine set a personal key in the Windows user environment, using the placeholder below. Open a new terminal, restart Codex if it launches the project and restart the services. GEMINI_MODEL optionally selects a supported model. Do not place the key in the front end or source control.

~~~powershell
setx GEMINI_API_KEY "YOUR_OWN_KEY"
~~~

## 16. File locations

The working folder is %USERPROFILE%\Downloads\TradeBridge_Project. Relative paths inside the delivery match this directory.

| Folder | Contents |
|---|---|
| 00_PROJECT_DOCUMENTS | Original English project scope and local account file |
| 01_SOURCE_CODE/tradebridge | Git repository, README, Maven, Vue, scripts and infrastructure |
| 02_DATABASE_AND_SEED_DATA | Service-specific SQL and reset notes |
| 03_DOCUMENTATION | Engineering report, API, architecture and change history |
| 04_TESTING_AND_VERIFICATION | Acceptance report, traceability, register and raw results |
| 05_SCREENSHOTS_AND_EVIDENCE | Browser captures |
| 06_PRESENTATION | Editable TradeBridge.pptx with notes and TradeBridge.pdf for projection |
| 07_DEMONSTRATION | TradeBridge.mp4, Narration.md and bilingual SRT |
| 08_BACKUPS | Source archives, Git bundle and checksums |

## 17. Backups

08_BACKUPS/TradeBridge-final-source.zip contains the current source, documentation and scripts. TradeBridge.bundle retains commit history. Manifest.txt records the full final revision and SHA-256 digests. The package omits generated keys, live databases, browser binaries, dependency folders and build outputs. Retain the local runtime directory for the original working data.

## 18. Before presenting

1. Check your name and student number on slide 1. Add a class if your instructor requires one.
2. Review slide 11 and the closing narration. Describe your own work and AI assistance accurately.
3. Rehearse the sequence with Narration.md. The MP4 contains bilingual captions and no spoken track. Add your own narration if your teacher requires it.
4. Arrange a separate operator’s clean installation using only the delivered instructions. Record the result in T14.
