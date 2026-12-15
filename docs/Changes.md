# Development record

## 15 December 2026

Added a green and sage storefront with a swipeable featured collection and pointer-responsive product photos. The carousel supports keyboard controls, a persistent pause setting and reduced motion. Added bilingual sorting, stock filtering, new arrivals, related products and locally saved items. Added 16 product listings and ten fictional customers using additive database scripts. The administrator directory hides benchmark accounts by default.

The production frontend build and browser checks passed. All ten new logins worked. The gateway rejected unauthenticated and customer access to the directory. One simulated order reserved all 16 new listings. Cancelling the order restored all 16 quantities. See Storefront.txt and the nova screenshots in the distribution for the updated checks. The 12-slide presentation and the 7:50 bilingual walkthrough use the current storefront. Media-checks.txt records the two demonstration orders and file checksums.

## 14 December 2026

2026-12-14. Windows 11 x64, Temurin 17.0.21.1+2, Maven 3.9.9, Node 26.15.0, npm 11.21.3, Git 2.56.1, curl 8.23.0, Docker Linux 29.10.1 and Compose 5.8.1. Reused healthy Nacos 2.2.1. Redis 7.4.12 returned PONG. Ports available apart from Nacos. The Windows Python 3.15 launcher lacks its library and pip. Used bundled Python 3.12.16 with pip, Pillow, python-docx and python-pptx. Local setup uses Redis 6379, H2 9092 and no optional dashboard (8858). Default unpaid period 30 minutes. Gemini configuration present. Downloads scope matches original by SHA256.

Phase 2. T01 reached. Nacos reported 8071, 8072, 8081, 8091, 8092 and gateway 7000. Node 26 ran Vite 5.4.21. Locked MyBatis-Plus 3.5.7, Sentinel core 1.8.6, H2 2.1.214 and Nacos client 2.2.1. Overlapping Maven downloads caused a partial POM warning. Stopped the duplicate task and confirmed package and dependency trees.

Phase 3. Demo prices are CNY 6 to 329. BCrypt demo credentials are distributed separately. Spring proxies left directly accessed fields null, so counters and recovery now use methods. Tests T02 to T05 observed a full 658 CNY transaction, a single stock winner, no duplicate payment and recovered inventory 25 to 24 to 25. Added public /api/store for live settings and admin demo /api/demo/cache. Fault injection is limited to the demo profile.

Phase 4. T06 to T10 passed through 7000. Both provider ports observed. Sentinel rejected 12 of 36 test submissions, the probe circuit opened and recovered, Redis served a repeated read and both locale keys were invalidated. Nacos changed the limit from 40 to 3 and expiry from 1800 to 3 seconds with identical process start time. Restored configuration. Added admin demo /api/demo/recovery for failed orders.

Phase 5. Built Vue navigation, bilingual retail and operations views, including per-order snapshots and service diagnostics. Fixed a TypeScript single-line script parsing issue. vue-tsc and Vite production build passed. Chat deferred to Phase 7.

Phase 6. Selected and visually inspected 14 different Wikimedia Commons images. Local WebP exports are 960 by 750. Attribution and licensing are in front-end/public/assets/credits.txt. Initial Chromium load raced Vite optimization. Verified the page at 375 and 1440 after optimization and adjusted mobile spacing.

Phase 7. English and Simplified Chinese use separate dictionaries and stored product and FAQ fields. Both purchase flows and mobile views passed. The listed Gemini 2.5 Flash Lite model returned 404. The replacement adapter discovered Gemini 3.1 Flash Lite and produced six live responses. Restricted unsupported claims about refunds after reviewing Chinese output. Added a labelled timeout simulation and a mocked timeout test. Changed Java version detection to use stdout for Windows PowerShell compatibility.

Phase 8. The integrated suite ran at 5b3321c. It verified 20 concurrent checkouts, a last-unit race, simulated timeouts, cache counters and five governance demonstrations. Repeated the customer and administrator layouts at both requested widths. Translation retained the order ID, state and amount. The English and Chinese labels were reviewed against the checkout and dispatch actions. Error codes 4101–4105 identify stock, key, state, processing and payment conflicts. Code 5105 marks an interrupted checkout. See API.md for the full list.

Phase 9. Captured the browser session, added English and Chinese captions and prepared 12 slides with sources. The independent checkout directory at 2bc9a22 contained no prior runtime, database or build output. Maven, npm, the startup checks and separately timed fixture assertions passed. The outer output capture delayed a duplicate check until shutdown. See Evidence.md. Restored the original stack and confirmed the 40-item limit, 1,800-second expiry and all 28 visible test orders. A different operator still needs to reproduce the launcher for T14.

## Chat follow-up · 14 December 2026

Standalone greetings previously went through catalogue lookup and returned MISSING. Conversation.java now recognizes common greetings, wellbeing questions, thanks, farewells and requests for help in both languages. The assistant answers locally after the role and conversation checks. Product and order requests still require store evidence, including when they start with a greeting. Unmatched questions invite clarification. Run node front-end/chat-check.mjs from the repository with the Chromium setup described in the README and a live Gemini connection.

## Course milestone crosswalk

| Course milestone | Project phases and evidence |
|---|---|
| Selection and design | Phase 1, 2b3f9e7, scope tables and Design.md |
| Base skeleton | Phase 2, 55d7ff8, phase2.txt |
| Business implementation | Phase 3, 979bad3, business.txt |
| Governance | Phase 4, 1c81d59, governance.txt |
| Front-end integration | Phases 5–7, 9eb575b, 1b72e2e and 2fb2de9, qa.txt and assistant.txt |
| Deliverables | Phases 8–9, 5b3321c, 2bc9a22 and the final revision in Manifest.txt |
