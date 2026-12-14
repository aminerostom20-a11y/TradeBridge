# Evidence register

**TradeBridge · 14 December 2026 · mohamed amine rostom · 231091010**

Files in this table are relative to 04_TESTING_AND_VERIFICATION or 05_SCREENSHOTS_AND_EVIDENCE. The full route and rule crosswalk is in Requirements.md. Asterisks group matching filenames.

| Topic | Source of evidence | What to inspect |
|---|---|---|
| First service startup | phase2.txt | The initial service-registration gate. |
| Integrated build | reproduction.log, services.txt, Nacos.png | Maven and Vite, two user ports and all service names. |
| Clean Git checkout | clean-checkout.log, clean-seed.txt | Fresh checkout revision, launcher output and pre-shutdown fixture assertions. |
| Transaction | business.txt, order-traces.txt, recovery-state.txt | Use the IDs in Test-report.md to follow checkout and compensation. |
| Account and inventory | extended.txt | Profile editing, address isolation, product creation, invalid price, update and removal. |
| Access and discovery | governance.txt, gateway.png, balance.png | Preflight and rejection status, port and responding instance. |
| Degradation | sentinel-open.png, sentinel-recovery.png, governance.txt | Compare the probe statuses and the checkout burst separately. |
| Redis | redis.png, governance.txt | Compare read and query counters. T09 resets stock after the test. |
| Nacos | config-before.png, config-live.png, governance.png | Limit 40 → 12 → 40 at the same server start time. The integration test used 3. |
| Storefront | storefront.png, catalog-*, product-*, cart-*, checkout-*, order-*, complete-*, history-*, profile-* | Compare en and zh-CN files. The full purchase runs are in qa.txt. |
| Staff | admin-*, dispatch-*, editor-*, inventory-*, services-* | Compare both roles and language choices, confirmed quantities and order actions. |
| States | login.png, incorrect-login.png, register-validation.png, loading.png, empty-*, network-error.png, unauthorized.png, denied-*, cancelled.png | Browser states captured from the running store. Delayed and aborted requests were controlled test cases. |
| Responsive checks | mobile-*, checkout-check-*, detail-check-*, shopper-chat-*, staff-chat-*, extra.txt | 375 and 1440 pixel samples. The two mobile filenames ending with a hyphen correspond to the home page. |
| Customer chat | chat-customer.png, chat-order.png, chat-denied.png, chat-inset.png | Product sources, own-order lookup and sales denial. The inset crops the actual customer screenshot for slide 9. |
| Admin chat | chat-admin.png, chat-draft.png, chat-fallback.png | Calculated totals, a draft requiring review and a simulated provider timeout. |
| Model verification | assistant.txt, assistant-junit.txt | Six live responses with source extracts and separate deterministic mock assertions. |
| Performance | measure.txt, governance.txt | Raw elapsed times, statuses, fallback and cache counters. |
| Presentation and video | Media-checks.txt, Narration.md in 07_DEMONSTRATION | File verification, captioned recording, per-cue instructions and checksums. |

## Provenance

The core run used 5b3321c. The English and Chinese screenshots came from Chromium sessions on a local Windows installation. Live QA, video and browser tests ran sequentially, so their order counts differ. All customers and addresses are fictional. The launcher writes working logs and local keys into .runtime. Only selected evidence is distributed.

On the fresh checkout, the parent shell retained redirected output while the child processes served the store. The standalone assertions in clean-seed.txt ran during that live window. A duplicate invocation queued by the outer capture script ran after the checkout was stopped and received a connection refusal. This explains the extra attempt. Use a second PowerShell window for checks while the store is running. No application edits were required.
