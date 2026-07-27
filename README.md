# SmartTrack — NEPSE Portfolio Tracker

A Spring Boot + Thymeleaf web application for tracking NEPSE (Nepal Stock Exchange)
portfolios, with a from-scratch K-Means clustering engine that detects behavioral
trading patterns (revenge trading, early exits, overtrading), a capital gains tax
optimizer, and live market data pulled through a companion proxy service.

Built as a BCA capstone project (Tribhuvan University, Texas International College).

## Features

- **Google OAuth2 login** — no passwords to manage, one account per Google identity.
- **Multi-portfolio tracking** — buy/sell transactions, WACC, unrealized P/L, CSV import from Meroshare exports.
- **Live market data** — current price, day change, sector, turnover, and volume per stock via a Flask/Python proxy in front of NEPSE.
- **Behavioral trading journal** — tag every trade with a rationale (technical breakout, FOMO, dividend harvesting, etc.) and see which rationales actually make money.
- **K-Means clustering engine** — a hand-rolled implementation (Lloyd's algorithm + K-Means++ initialization, min-max normalized 5-dimensional feature vectors) that groups your *losing* trades into behavioral clusters instead of just reporting raw stats.
- **Capital Gains Tax (CGT) optimizer** — flags stock lots approaching Nepal's long-term CGT threshold so you can plan exits.
- **Sector concentration / liquidity analysis** — Herfindahl–Hirschman Index (HHI) on your holdings, plus 15-day momentum trend detection.
- **CSV export** of your full portfolio with live-priced unrealized P/L.
- **Light/dark theme**, persisted per browser.

## Tech stack

| Layer      | Technology                                                   |
|------------|----------------------------------------------------------------|
| Backend    | Java 17, Spring Boot, Spring Security (OAuth2 client), Spring Data JPA |
| Frontend   | Thymeleaf, Bootstrap 5, vanilla JS                             |
| Database   | MySQL                                                           |
| Market data| A companion Flask/Python proxy service (separate project) that scrapes/serves live NEPSE data |
| Build      | Maven                                                           |

## Project structure

```
src/main/java/com/nepse/tracker/
├── config/          # Spring Security + bean configuration
├── controller/       # MVC (page) and REST (@RestController) endpoints
├── dto/               # Request/response data transfer objects
├── entity/            # JPA entities
├── exception/         # Global REST exception handling
├── repository/        # Spring Data JPA repositories
├── security/           # OAuth2 login success handler
└── service/             # Business logic (portfolio math, clustering, tax rules, market proxy client)

src/main/resources/
├── static/css/          # Shared stylesheets (theme tokens, layout shell, components)
├── static/js/            # Shared client-side scripts (theme toggle)
└── templates/
    ├── fragments/         # Reusable Thymeleaf fragments (head assets, sidebar nav)
    └── *.html               # Page templates
```

## Getting started

### Prerequisites

- Java 17+
- Maven (or use the included `./mvnw` wrapper)
- MySQL 8+
- A running instance of the [NEPSE market data proxy](#market-data-proxy) (optional — the app degrades gracefully with cached/fallback data if it's offline)
- A Google Cloud OAuth 2.0 Client ID (for login)

### 1. Configure environment variables

Copy `.env.example` and fill in real values (or export the same variable names in
your shell / IDE run configuration):

```bash
cp .env.example .env
```

You'll need, at minimum:

- `DB_USERNAME` / `DB_PASSWORD` — your local MySQL credentials
- `GOOGLE_CLIENT_ID` / `GOOGLE_CLIENT_SECRET` — from [Google Cloud Console](https://console.cloud.google.com/apis/credentials)

None of these are hardcoded in the repo — `application.properties` reads them all
from the environment, with safe local-dev defaults where possible.

### 2. Create the database

```sql
CREATE DATABASE nepse_portfolio_db;
```

Spring will auto-create/update the schema on startup (`spring.jpa.hibernate.ddl-auto=update`).

### 3. Run the app

```bash
./mvnw spring-boot:run
```

The app starts on `http://localhost:8080` by default.

### Market data proxy

Live prices, sector data, and the dashboard market summary card are served by a
separate Flask/Python proxy service (not included in this repository). Point the
app at it with `MARKET_PROXY_URL` (defaults to `http://127.0.0.1:5000`). If the
proxy is unreachable, the app logs a warning and falls back to last-known/WACC
values instead of failing.

## Security notes

- OAuth2 client secrets and database credentials are **never** committed — they're
  read from environment variables (see `.env.example`).
- If you're cloning a fork of this repo that had real credentials committed to an
  earlier history, rotate those credentials before making the repo public.

## License

MIT — see [LICENSE](LICENSE).

---

Designed & built by Shiva Acharya.
