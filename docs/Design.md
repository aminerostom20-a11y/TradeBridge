# TradeBridge • Architecture-Based Software Development
mohamed amine rostom · 231091010

The mall-cloud example supplies the providers and order consumer. TradeBridge adds a bilingual catalogue, shared replica storage, reservation recovery, customer and store workflows and a read-only assistant.

```mermaid
flowchart LR
 UI[Vue 5173] --> GW[Gateway 7000]
 GW --> U[User 8071 and 8072]
 GW --> P[Product 8081]
 GW --> O[Order 8091]
 GW --> A[Assistant 8092]
 A --> O
 A --> P
 A --> G[Gemini]
 O -->|Feign + LoadBalancer| U
 O -->|Feign| P
 P --> R[Redis 6379]
 U --> DB1[(Users and addresses)]
 P --> DB2[(Products and reservations)]
 O --> DB3[(Orders and cart)]
 A --> DB4[(Knowledge and sessions)]
 N[Nacos 8848] -. discovery .-> GW
 N -. live configuration .-> O
```

Separate databases use H2 TCP 9092. Both user replicas share user data. Sentinel protects checkout and chat. The common library supplies contracts, validation and JWT checks.

```mermaid
sequenceDiagram
 Vue->>Gateway: POST /api/orders + JWT + key
 Gateway->>Order: Authenticated request and trace
 Order->>Order: Deduplicate and save PENDING
 Order->>User: Validate account and address
 User-->>Order: Profile snapshot
 Order->>Product: Reserve all items by order ID
 Product-->>Order: Priced lines
 alt committed
 Order->>Order: Save snapshots and CREATED
 Order-->>Vue: CNY aggregate via gateway
 else interrupted
 Order->>Product: Check and release reservation
 Order->>Order: Record FAILED and resolved recovery
 end
```
