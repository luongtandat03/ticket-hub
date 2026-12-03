# Ticket Hub (Ticketer)

A concert ticketing website, from browsing concerts to picking seats, paying with VNPay and getting a QR ticket,
built to stay correct under flash-sale traffic: **no seat is sold twice and no ticket is oversold**, even when
thousands of buyers click at the same moment.

- **Frontend:** React 19 + Vite + Tailwind CSS, the customer site and an admin dashboard.
- **Backend:** Java 25 + Spring Boot 3.5, a multi-module Domain-Driven Design project with MySQL, Redis and Kafka.

![Java](https://img.shields.io/badge/Java-25-orange)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.5-brightgreen)
![React](https://img.shields.io/badge/React-19-61dafb)
![Tests](https://img.shields.io/badge/backend%20tests-400%2B-success)

![Home page](docs/images/home.jpg)

## Contents

- [Features](#features)
- [Screenshots](#screenshots)
- [How it works](#how-it-works)
- [Tech stack](#tech-stack)
- [Run it locally](#run-it-locally)
- [Using the site](#using-the-site)
- [Configuration](#configuration)
- [API](#api)
- [Testing](#testing)
- [Deployment](#deployment)
- [Project structure](#project-structure)
- [Troubleshooting](#troubleshooting)
- [Roadmap](#roadmap)

## Features

**For buyers**

- Browse concerts and search by singer, date or city.
- Pick a show time, then choose seats on the seat map. Chosen seats are held for you for 10 minutes.
- Cart and checkout with a countdown, an optional discount code, and payment through VNPay.
- An e-ticket with a QR code after payment; staff scan it at the door.
- Accounts: sign-up with an email code, log in with username, email or phone, Google sign-in, forgotten password.
- Profile with orders and payments, singers page, blog, reviews, FAQ and contact page.

**For the admin** (`/admin/manager`)

- Monthly revenue, tickets sold, pending and cancelled orders, compared with the month before.
- Revenue by day chart and the best-selling concerts.
- Order list and an Excel export that runs in the background and downloads from S3.
- Approve customer reviews before they appear on the site.

## Screenshots

| | |
|---|---|
| ![Concert list](docs/images/concerts.jpg) **Concerts** with search and filters | ![Show times](docs/images/concert-showtimes.jpg) **Concert page**: pick a show time |
| ![Seat map](docs/images/seat-map.jpg) **Seat map**: two seats selected, taken seats in dark blue | ![Cart](docs/images/cart.jpg) **Cart**: seats held for 10 minutes |
| ![Checkout](docs/images/checkout.jpg) **Checkout**: discount code, pay with VNPay | ![Profile](docs/images/account.jpg) **Profile**: orders and payments |
| ![Admin dashboard](docs/images/admin-dashboard.jpg) **Admin dashboard** (sample figures) | ![Login](docs/images/login.jpg) **Log in** with password or Google |

<details>
<summary>Whole home page, and the phone layout</summary>

![Whole home page](docs/images/home-full.jpg)

<img src="docs/images/home-mobile.jpg" alt="Home page on a phone" width="320">

</details>

## How it works

The interesting part is the backend: many people competing for the same seats, payments that can fail or arrive
twice, and messages that must not be lost when Kafka is down.

- **One seat, one buyer.** A hold is a single conditional update that only succeeds if every chosen seat is still
  free, so two buyers can never hold the same seat. The k6 "seat rush" test checks this under load.
- **No overselling.** Ticket stock is deducted atomically in Redis with a Lua script, confirmed in MySQL, and
  given back in Redis if the database step fails.
- **Nothing lost when Kafka is down.** Booking and email events are written to an outbox table in the same
  transaction as the data; a job publishes them to Kafka and retries until it succeeds. Consumers retry and send
  failures to a dead-letter topic.
- **Unpaid orders clean themselves up.** Orders not paid within the payment window are cancelled, their seats
  released and their stock restored; safety-net jobs (with a distributed lock, so only one server runs them)
  catch anything the timers missed.
- **VNPay payments** are verified with HMAC-SHA512, amounts are checked, and the IPN callback is idempotent.
- **Fast reads:** concert data goes through a local cache, then Redis, then MySQL, with Redisson locks against
  cache stampedes and cache invalidation over Kafka.
- **Orders are split into monthly tables** (`tbl_ticket_order_yyyyMM`), created on demand.
- **Security:** JWT access and refresh tokens, logout blacklist in Redis, Google sign-in with PKCE,
  per-user/per-IP rate limiting with `429` and `Retry-After`.

### Buying seats

```mermaid
sequenceDiagram
    participant B as Browser
    participant API as Backend
    participant DB as MySQL
    participant R as Redis

    B->>API: GET /shows/{showId}/seats
    API-->>B: seat map (AVAILABLE / RESERVED / MINE)
    B->>API: POST /shows/{showId}/holds {seatIds}
    API->>DB: hold the seats only if all are still free
    alt a seat was just taken
        API-->>B: 409, pick again
    else held
        API-->>B: holdId, expires in 10 minutes
    end
    B->>API: POST /holds/{holdId}/order
    API->>DB: one transaction: insert order, decrease stock, link seats to the order
    API->>R: update stock cache, schedule the payment timeout
    API-->>B: orderNumber
    B->>API: POST /payment/create?orderNumber=...&discountCode=...
    API-->>B: VNPay payment URL
```

### Payment with VNPay

```mermaid
sequenceDiagram
    participant B as Browser
    participant API as Backend
    participant V as VNPay
    participant DB as MySQL

    B->>V: pay on VNPay's page
    V->>API: GET /payment/callback (IPN)
    API->>API: verify HMAC-SHA512 signature
    API->>DB: check amount and status (idempotent)
    alt paid
        API->>DB: mark order PAID, seats SOLD, outbox "send ticket email"
    else failed
        API->>DB: mark FAILED, cancel order, release seats, restore stock
    end
    API-->>V: {"RspCode":"00"}
    V-->>B: back to /payment/callback on the site, which shows the QR ticket
```

### Booking through Kafka (queue mode)

```mermaid
sequenceDiagram
    participant C as Client
    participant API as Backend
    participant DB as MySQL
    participant Job as OutboxPublisherJob
    participant K as Kafka
    participant W as Order consumer

    C->>API: POST /order/mq
    API->>API: deduct stock in Redis
    API->>DB: one transaction: order_queue row + outbox event
    API-->>C: token (PENDING)
    loop every second
        Job->>DB: read pending outbox events
        Job->>K: publish and wait for the ack
        Job->>DB: mark published
    end
    K->>W: PlaceOrder message
    W->>DB: create the order, update the queue status
    C->>API: GET /order/status/{token}
```

### Backend modules

Dependencies point inwards: the domain knows nothing about Spring MVC, Redis or Kafka.

```mermaid
flowchart TD
    start[ticket-hub-backend-start] --> controller[ticket-hub-backend-controller]
    controller --> application[ticket-hub-backend-application]
    application --> domain[ticket-hub-backend-domain]
    infrastructure[ticket-hub-backend-infrastructure] --> domain
```

| Module | Responsibility |
|---|---|
| `ticket-hub-backend-domain` | Entities (`Ticket`, `TicketShow`, `ShowSeat`, `TicketOrder`, `PaymentTransaction`, `User`, `OutboxEvent`…), repository interfaces, domain services |
| `ticket-hub-backend-infrastructure` | JPA and native SQL repositories, Redis, distributed locks, rate limiter, Kafka producers, VNPay, Google, S3 |
| `ticket-hub-backend-application` | Use cases (booking, seats, payment, auth, export, content), caches, outbox, scheduled jobs, Kafka consumers |
| `ticket-hub-backend-controller` | REST API, Spring Security, JWT filter, `@RateLimit` interceptor, WebSocket config |
| `ticket-hub-backend-start` | Spring Boot entry point and `application.yml` |

## Tech stack

| Area | Technology |
|---|---|
| Frontend | React 19, TypeScript, Vite, Tailwind CSS 4, HeroUI, TanStack Query, React Hook Form + Zod |
| Backend | Java 25 (virtual threads), Spring Boot 3.5, Spring Security, Spring Data JPA, MapStruct |
| Storage | MySQL 8 (monthly order tables), Redis 8, AWS S3 (images, Excel exports) |
| Concurrency and cache | Redis Lua scripts, Redisson, Guava cache |
| Messaging | Apache Kafka 4, transactional outbox, dead-letter topic |
| Payment and login | VNPay sandbox, Google OAuth (PKCE), JWT |
| Email and files | Spring Mail + Thymeleaf templates, EasyExcel |
| Testing | JUnit 5, Mockito, MockMvc; k6 load tests |
| Operations | Docker Compose, Caddy (HTTPS), Prometheus, Grafana, ELK, Jenkins |

## Run it locally

### What you need

- JDK 25 and Maven 3.9+
- Docker with Docker Compose
- Node.js 22 and pnpm 10 (npm works too)

### 1. Create `.env`

Create `.env` in the project root (it is git-ignored). The backend reads it by itself
(`spring.config.import` in `application.yml`), and Docker Compose uses it for the MySQL container.

Every variable must be present or the backend will not start. For a service you have not set up yet
(VNPay, Google, Gmail, S3), keep the placeholder: the site runs and only that feature fails.
What each one does is in [Configuration](#configuration).

```properties
DATABASE=tickethub
MYSQL_ROOT_USERNAME=root
MYSQL_ROOT_PASSWORD=change-me
MYSQL_URL=jdbc:mysql://localhost:3316/tickethub?useSSL=false&allowPublicKeyRetrieval=true
SPRING_DATA_REDIS_HOST=localhost
SPRING_DATA_REDIS_PORT=6319
BACKEND_IP=1122
FRONTEND_URL=http://localhost:5173

# JWT: Base64 keys of at least 512 bits, e.g. from `openssl rand -base64 64`
EXPIRY_MINUTES=15
EXPIRY_DAY=7
ACCESS_KEY=replace-with-base64-key
REFRESH_KEY=replace-with-another-base64-key
TICKET_QR_SECRET=replace-with-a-long-random-string

# VNPay sandbox (https://sandbox.vnpayment.vn)
TERMINAL_ID=not-set
SECRET_KEY=not-set
VNP_URL=https://sandbox.vnpayment.vn/paymentv2/vpcpay.html
VNP_API_URL=https://sandbox.vnpayment.vn/merchant_webapi/api/transaction
IP=127.0.0.1

# Google sign-in (Google Cloud Console, OAuth client)
CLIENT_ID=not-set
CLIENT_SECRET=not-set
GOOGLE_REDIRECT_URI=http://localhost:5173/auth/google/callback

# Gmail app password for OTP and ticket emails
MAIL_PASSWORD=not-set

# AWS S3 for concert images and Excel exports
AWS_REGION=ap-southeast-1
AWS_S3_BUCKET=not-set
AWS_ACCESS_KEY_ID=
AWS_SECRET_ACCESS_KEY=
```

### 2. Start MySQL, Redis and Kafka

```bash
cd environment
docker compose -f docker-compose-mininal.yaml --env-file ../.env up -d
```

On the first start MySQL runs `environment/mysql/init/ticket_init.sql` (schema and two sample concerts).

### 3. Load the demo data

The sample concerts in `ticket_init.sql` are dated 2024, so the home page would be empty. The demo seed moves them
to the coming weeks, adds shows with seat maps, and creates two accounts:

```bash
docker exec -i pre-event-mysql mysql -uroot -p<MYSQL_ROOT_PASSWORD> < environment/mysql/seed/demo-data.sql
```

In PowerShell, which has no `<`:

```powershell
Get-Content environment/mysql/seed/demo-data.sql | docker exec -i pre-event-mysql mysql -uroot -p<MYSQL_ROOT_PASSWORD>
```

| Account | Password | Use |
|---|---|---|
| `demo` | `Demo@123` | buying tickets |
| `admin` | `Admin@123` | admin dashboard at `/admin/manager` |

These passwords are public: never run the demo seed on a server.

### 4. Run the backend

```bash
mvn clean install -DskipTests
mvn -pl ticket-hub-backend-start spring-boot:run
```

The API listens on http://localhost:1122. Swagger UI: http://localhost:1122/swagger-ui/index.html

After changing backend code, run `mvn install -DskipTests` again: `spring-boot:run` on one module uses the
installed jars of the others.

### 5. Run the frontend

```bash
cd ticket-hub-frontend
pnpm install
pnpm dev
```

Open http://localhost:5173. Vite forwards `/api/*` to the backend on port 1122.

### Local services

| Service | Address |
|---|---|
| Website | http://localhost:5173 |
| Backend API | http://localhost:1122 |
| Swagger UI | http://localhost:1122/swagger-ui/index.html |
| MySQL | localhost:3316 |
| Redis | localhost:6319 |
| Kafka | localhost:9094 |

Other compose files in `environment/`:

| File | Starts |
|---|---|
| `docker-compose-mininal.yaml` | MySQL, Redis, Kafka (everything the backend needs) |
| `docker-compose-dev.yml` | MySQL, Redis, Prometheus, Grafana, exporters, Elasticsearch, Logstash, Kibana |
| `docker-compose-broker-kafka.yaml` | Kafka and Kafka UI |
| `docker-compose-nginx.yaml` | Nginx in front of several backend instances |

## Using the site

1. **Find a concert** on the home page or under *Concerts*, and open it.
2. **Pick a show time** and press *Book Now*.
3. **Choose seats** on the map (light blue = free, dark blue = taken, red = yours) and press *Checkout*.
   You need to be logged in; the seats are now held for 10 minutes.
4. **Check the cart**, then *Checkout Now*. Enter a discount code if you have one and continue to VNPay.
5. **Pay on VNPay's sandbox page.** VNPay's public test card:

   | Bank | Card number | Card holder | Issue date | OTP |
   |---|---|---|---|---|
   | NCB | 9704198526191432198 | NGUYEN VAN A | 07/15 | 123456 |

6. VNPay sends you back to the site, which shows the **ticket with its QR code**. It is also under
   *My Account → Orders*, and is emailed when mail is configured.
7. **Admin:** log in as `admin` and open http://localhost:5173/admin/manager to see the month's sales,
   export orders to Excel and approve reviews.

Unpaid orders are cancelled automatically when the payment window ends, and their seats go back on sale.

## Configuration

All values go into `.env` in the project root.

| Variable | Used for | Example |
|---|---|---|
| `BACKEND_IP` | HTTP port of the backend | `1122` |
| `FRONTEND_URL` | allowed CORS origin, VNPay return URL | `http://localhost:5173` |
| `DATABASE` | database created by the MySQL container | `tickethub` |
| `MYSQL_URL` | JDBC URL | `jdbc:mysql://localhost:3316/tickethub?useSSL=false&allowPublicKeyRetrieval=true` |
| `MYSQL_ROOT_USERNAME`, `MYSQL_ROOT_PASSWORD` | database account (the password also sets up the MySQL container) | `root` / `change-me` |
| `SPRING_DATA_REDIS_HOST`, `SPRING_DATA_REDIS_PORT` | Redis | `localhost` / `6319` |
| `EXPIRY_MINUTES`, `EXPIRY_DAY` | access token minutes, refresh token days | `15` / `7` |
| `ACCESS_KEY`, `REFRESH_KEY` | JWT signing keys, Base64, at least 512 bits | `openssl rand -base64 64` |
| `TICKET_QR_SECRET` | signs the QR codes on tickets | a long random string |
| `TERMINAL_ID`, `SECRET_KEY` | VNPay `vnp_TmnCode` and hash secret | from the VNPay sandbox |
| `VNP_URL` | VNPay payment page | `https://sandbox.vnpayment.vn/paymentv2/vpcpay.html` |
| `VNP_API_URL` | VNPay query API | `https://sandbox.vnpayment.vn/merchant_webapi/api/transaction` |
| `IP` | `vnp_IpAddr` sent to VNPay | `127.0.0.1` |
| `CLIENT_ID`, `CLIENT_SECRET` | Google OAuth client | from Google Cloud Console |
| `GOOGLE_REDIRECT_URI` | Google redirect, a frontend page | `http://localhost:5173/auth/google/callback` |
| `MAIL_PASSWORD` | Gmail app password; the sender address is `spring.mail.username` in `application.yml` | |
| `AWS_REGION`, `AWS_S3_BUCKET` | S3 bucket for images and Excel exports | `ap-southeast-1` / your bucket |
| `AWS_ACCESS_KEY_ID`, `AWS_SECRET_ACCESS_KEY` | S3 credentials | |

Frontend: `VITE_API_URL` (default `/api`) is the API address the browser calls.

Keep comments on their own lines in `.env`: the backend reads it as a properties file, so text after a value
becomes part of the value.

## API

Swagger UI (http://localhost:1122/swagger-ui/index.html) lists every endpoint. Browsing is public;
booking, payment and account endpoints need `Authorization: Bearer <access token>`; admin endpoints need the
`admin` account.

| Area | Endpoints |
|---|---|
| Accounts | `POST /identity/auth/register`, `/confirm`, `/resend`, `/login`, `/refresh`, `/forgot-password`, `/reset-password`; `GET /identity/auth/google/start`, `POST /identity/auth/google/callback`; `POST /identity/logout`; `GET /identity/me`, `PUT /identity/me/password`, `DELETE /identity/me` |
| Concerts | `GET /ticket`, `/ticket/{id}`, `/ticket/{id}/details`, `/ticket/detail/{classId}`, `/ticket/{id}/shows`, `/singers` |
| Seats | `GET /shows/{showId}/seats`, `POST /shows/{showId}/holds`, `DELETE /holds/{holdId}`, `POST /holds/{holdId}/order` |
| Orders | `GET /order/me`, `GET /order/{orderNumber}`, `GET /order/{orderNumber}/qr`, `DELETE /order/{orderNumber}/cancel`, `POST /order/cas`, `POST /order/mq`, `GET /order/status/{token}` |
| Payment | `POST /payment/create?orderNumber=&method=&discountCode=`, `GET /payment/callback` (VNPay IPN), `POST /discounts/check` |
| Content | `GET /posts`, `/posts/popular`, `/posts/{slug}`; `GET /reviews`, `POST /reviews` |
| Admin | `POST /ticket`, `POST /ticket/{id}/shows`, `GET /order/stats?nTable=yyyyMM`, `GET /order/list/page`, `GET /order/verify?code=`, `POST /export/jobs?nTable=yyyyMM`, `GET /export/jobs/{jobId}`, `GET /reviews/waiting`, `PATCH /reviews/{id}/approve`, `GET /payment` |

Every response uses the same envelope:

```json
{ "status": 200, "message": "Get Ticket Success", "data": { }, "timestamp": 1764652800000 }
```

## Testing

```bash
mvn test                      # 400+ backend unit tests (JUnit 5, Mockito, MockMvc)
cd ticket-hub-frontend
pnpm lint && pnpm build       # frontend lint and type check
```

The backend tests need no MySQL, Redis or Kafka. Tests marked `@Disabled("BUG: …")` describe known bugs and are
switched on once the bug is fixed.

Load tests with [k6](https://k6.io) live in `benchmark/k6/` (see its README): booking through `/order/cas` and
`/order/mq`, the seat rush (checks that no seat goes to two buyers), cached ticket reads and site browsing.
Turn the rate limiter off while measuring: `--rate-limit.enable=false`.

[//]: # ()
[//]: # (## Deployment)

[//]: # ()
[//]: # (`deploy/` runs the whole site on one server with Docker Compose: Caddy &#40;automatic HTTPS&#41; in front of the)

[//]: # (frontend and the backend, with MySQL, Redis and Kafka on a private network. The backend jar is built inside)

[//]: # (Docker, so the server needs only Docker &#40;x86 and ARM both work&#41;.)

[//]: # ()
[//]: # (```bash)

[//]: # (cp deploy/.env.example deploy/.env      # fill in domain, passwords and keys)

[//]: # (docker compose -f deploy/docker-compose.prod.yml up -d --build)

[//]: # (```)

[//]: # ()
[//]: # (The server needs a domain pointing at it and ports 80 and 443 open. After the first start, add the domain to)

[//]: # (the Google OAuth client &#40;`https://<domain>/auth/google/callback`&#41; and set the VNPay IPN URL to)

[//]: # (`https://<domain>/api/payment/callback`. Back up the database regularly with `mysqldump`.)

[//]: # ()
[//]: # (`Jenkinsfile` is the CI pipeline used so far: tests, Docker images, Docker Hub, deploy on the Jenkins host.)

## Project structure

```
ticket-hub/
├── ticket-hub-backend-domain/          entities, repository interfaces, domain services
├── ticket-hub-backend-infrastructure/  database, Redis, Kafka, VNPay, Google, S3
├── ticket-hub-backend-application/     use cases, caches, jobs, Kafka consumers
├── ticket-hub-backend-controller/      REST API and security
├── ticket-hub-backend-start/           Spring Boot app and application.yml
├── ticket-hub-frontend/                React site and admin dashboard
├── environment/                        Docker Compose, MySQL init and demo seed, monitoring
├── deploy/                             production Docker Compose and Caddy
├── benchmark/                          k6 and JMeter load tests
├── uml/                                diagrams
└── docs/images/                        screenshots for this README
```

[//]: # ()
[//]: # (## Troubleshooting)

[//]: # ()
[//]: # (| Problem | Fix |)

[//]: # (|---|---|)

[//]: # (| Home page says "No concerts match your search" | Run the demo seed &#40;step 3&#41;; the sample concerts are dated in the past |)

[//]: # (| `429 Too Many Requests` | The rate limiter &#40;50 requests a minute per IP or user&#41;. Wait, or start the backend with `--rate-limit.enable=false` locally |)

[//]: # (| Backend stops with `'value' must only contain valid chars` | `management.endpoints.web.exposure.include` must be `health,prometheus` on one line, or one endpoint per list item |)

[//]: # (| Backend stops with `Could not resolve placeholder` | A variable is missing from `.env`; copy the full list from step 1 |)

[//]: # (| Code changes do not show up when running the backend | Run `mvn install -DskipTests` before `spring-boot:run` |)

[//]: # (| Port already in use | Another MySQL, Redis or Kafka is running; stop it or change the published port in the compose file |)

[//]: # (## Roadmap)

[//]: # ()
[//]: # (- [ ] Database migrations with Flyway instead of one init script)

[//]: # (- [ ] Integration tests with Testcontainers &#40;MySQL, Redis, Kafka&#41;)

[//]: # (- [ ] Live seat map over WebSocket)

[//]: # (- [ ] Contact form and newsletter backend)

[//]: # (- [ ] AI chat assistant &#40;backend in progress&#41;)

[//]: # (- [ ] CI/CD with GitHub Actions)

[//]: # (- [ ] Tracing with OpenTelemetry)

[//]: # (- [ ] Upgrade to Spring Boot 4)

## Author

**Luong Tan Dat**, [@luongtandat03](https://github.com/luongtandat03)
