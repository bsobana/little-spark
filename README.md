# Little Spark

Premium Angular and Spring Boot jewellery storefront for the **Little Spark — Sparkle Everyday** brand.

## Run

Backend:

```powershell
cd backend
C:\Tools\apache-maven-3.9.12\bin\mvn.cmd spring-boot:run
```

Frontend:

```powershell
cd frontend
npm install
npm start -- --host 127.0.0.1 --port 4200
```

Open `http://localhost:4200`. The API is at `http://localhost:8080/api/products`.

## Razorpay Test Mode

The application is configured to accept Test Mode keys only. Live keys are explicitly rejected by the backend.

### 1. Create a Razorpay account

1. Open https://dashboard.razorpay.com and sign up or log in.
2. Select **Test Mode** from the dashboard toggle.
3. Open **Account & Settings → API Keys**.
4. Generate or copy the Test Key ID and Test Key Secret.
5. Open **Account & Settings → Webhooks**, add the local/public webhook URL, and generate a webhook secret.

For local development, Razorpay cannot call `localhost` directly. Use a temporary HTTPS tunnel such as Razorpay-compatible ngrok or Cloudflare Tunnel and configure:

```text
https://your-tunnel.example/api/payments/webhook
```

Webhook events to enable:

- `payment.captured`
- `payment.failed`
- `order.paid`

### 2. Configure environment variables

Do not put credentials in Angular, `environment.ts`, source code, or Git.

PowerShell:

```powershell
$env:RAZORPAY_KEY_ID = "rzp_test_your_key_id"
$env:RAZORPAY_KEY_SECRET = "your_test_key_secret"
$env:RAZORPAY_WEBHOOK_SECRET = "your_test_webhook_secret"
```

Start the backend in the same PowerShell session:

```powershell
cd backend
C:\Tools\apache-maven-3.9.12\bin\mvn.cmd spring-boot:run
```

The backend reads these variables through `application.properties`. `backend/.env.example` documents the names only; it does not load credentials automatically.

### 3. Test payment methods

Razorpay Checkout supports:

- UPI
- Credit cards
- Debit cards
- Net Banking
- Supported wallets
- Cash on Delivery through the application backend

Use Razorpay Test Mode test cards/UPI details from the Razorpay dashboard. Do not use real card or bank details. The application does not mark an online payment successful until:

1. Razorpay returns a payment response.
2. The backend verifies the HMAC signature.
3. The backend fetches the payment from Razorpay.
4. The payment amount/order matches and status is `captured`.

The webhook endpoint independently updates captured or failed payments.

### 4. Live payments

Live payments remain disabled. Do not change `razorpay.mode=test` or configure `rzp_live_` keys until you explicitly approve live activation and production security review.

## Features

- Premium responsive homepage and brand shell
- Exact Little Spark logo in header and footer
- Twelve jewellery collections
- Search, collection filters and sorting
- Product cards with ratings, discounts and local artwork
- Product galleries, quantity controls and related products
- Persistent wishlist and shopping cart
- Server-authoritative pricing, delivery and order totals
- Razorpay Test Mode checkout and verified payment status
- Cash on Delivery
- Login/register experience
- BCrypt-backed customer accounts
- JWT authentication and logout revocation
- Email verification and password reset
- Customer-owned order access
- ADMIN-only product and order administration

## Architecture

Angular submits checkout items and customer details to Spring Boot. The backend reloads product prices and stock from PostgreSQL in production, creates the order, creates a Razorpay order when online payment is selected, verifies payment signatures, and exposes status APIs. Tests use isolated H2 databases. The frontend never receives or stores the Razorpay secret.

## PostgreSQL configuration

Set database credentials through environment variables:

```powershell
$env:DB_URL = "jdbc:postgresql://localhost:5432/little_spark"
$env:DB_USERNAME = "postgres"
$env:DB_PASSWORD = "your_private_database_password"
```

Flyway automatically applies migrations from `backend/src/main/resources/db/migration`. Flyway is disabled only for isolated test profiles.

## Verify

```powershell
cd backend
C:\Tools\apache-maven-3.9.12\bin\mvn.cmd test package

cd ../frontend
npm run build
```
