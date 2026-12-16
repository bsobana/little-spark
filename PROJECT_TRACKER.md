# Little Spark — 7-Phase Project Tracker

| Phase | Status | Completion | Evidence | Remaining work |
|---|---|---:|---|---|
| 1. Existing Project Audit | COMPLETED | 85% | Angular/Spring Boot source, README, routing and builds | Consolidate test and architecture documentation |
| 2. Database Setup | NEEDS TESTING | 82% | PostgreSQL/JDBC config, Flyway migration, H2 test isolation, persistent address/order entities, address API and order-history API | Real PostgreSQL server restart verification blocked by local installer/elevation |
| 3. Customer Login and Security | COMPLETED | 90% | JWT, Spring Security, BCrypt, verification, reset, guards, order ownership and tests | External SMTP, admin credential provisioning and production HTTPS |
| 4. Shopping Functionality | PARTIALLY COMPLETED | 70% | Catalogue, search, filter, sort, cart, wishlist and checkout | Server cart/wishlist, coupons, history and cancellation/refund |
| 5. Admin Dashboard | PARTIALLY COMPLETED | 20% | Protected ADMIN product mutation and order list APIs | Admin Angular dashboard and reporting |
| 6. Payment Integration | PARTIALLY COMPLETED / BLOCKED | 55% | Razorpay SDK, signature verification, COD, webhook, payment tests | Test/live credentials and real test transaction |
| 7. Deployment and Production | NOT STARTED | 20% | Local builds and H2 runtime | Production database, hosting, HTTPS, CI/CD and monitoring |

**Overall project completion: approximately 46%.**

## Phase 2 Evidence

- PostgreSQL JDBC dependency and Flyway dependency: `backend/pom.xml`
- PostgreSQL environment-variable datasource: `backend/src/main/resources/application.properties`
- Flyway initial migration: `backend/src/main/resources/db/migration/V1__initial_schema.sql`
- Persistent address entity: `backend/src/main/java/com/earringboutique/model/CustomerAddress.java`
- Persistent address repository/API: `backend/src/main/java/com/earringboutique/repository/CustomerAddressRepository.java`, `backend/src/main/java/com/earringboutique/controller/AddressController.java`
- Customer/address/order relationships: `backend/src/main/java/com/earringboutique/model/CustomerAddress.java`, `backend/src/main/java/com/earringboutique/model/CustomerUser.java`, `backend/src/main/java/com/earringboutique/model/CustomerOrder.java`
- Order-history API: `backend/src/main/java/com/earringboutique/controller/OrderController.java` — `GET /api/orders/my`
- JPA persistence test: `backend/src/test/java/com/earringboutique/DatabasePersistenceIntegrationTests.java`
- Test H2 isolation: `backend/src/test/resources/application.properties`

## Remaining Phase 2 Work

- Install or start PostgreSQL and set `DB_URL`, `DB_USERNAME` and `DB_PASSWORD`.
- Run Flyway migration against PostgreSQL.
- Verify users, addresses and orders survive a real application/database restart.
- Add PostgreSQL-specific integration tests or Testcontainers after PostgreSQL is available.

## Phase 3 Evidence

- Customer entity: `backend/src/main/java/com/earringboutique/model/CustomerUser.java`
- JWT service: `backend/src/main/java/com/earringboutique/service/JwtService.java`
- Spring Security: `backend/src/main/java/com/earringboutique/config/SecurityConfig.java`
- JWT filter: `backend/src/main/java/com/earringboutique/config/JwtAuthenticationFilter.java`
- Authentication APIs: `backend/src/main/java/com/earringboutique/controller/AuthController.java`
- Order ownership: `backend/src/main/java/com/earringboutique/model/CustomerOrder.java`
- Protected order APIs: `backend/src/main/java/com/earringboutique/controller/OrderController.java`
- Admin order APIs: `backend/src/main/java/com/earringboutique/controller/AdminOrderController.java`
- Angular auth service: `frontend/src/app/services/auth.service.ts`
- Angular route guard: `frontend/src/app/guards/auth.guard.ts`
- Angular bearer interceptor: `frontend/src/app/interceptors/auth.interceptor.ts`
- Verification/reset pages: `frontend/src/app/components/verify-email/`, `frontend/src/app/components/reset-password/`
- Backend integration tests: `backend/src/test/java/com/earringboutique/AuthSecurityIntegrationTests.java`
- Frontend tests: `frontend/src/app/services/auth.service.spec.ts`, `frontend/src/app/guards/auth.guard.spec.ts`

## Remaining Phase 3 Work

- Configure a real SMTP provider.
- Provision the initial ADMIN account using environment variables.
- Perform browser login, verification and reset end-to-end.
- Replace localStorage token storage with secure cookies or document XSS mitigations for the current JWT approach.
