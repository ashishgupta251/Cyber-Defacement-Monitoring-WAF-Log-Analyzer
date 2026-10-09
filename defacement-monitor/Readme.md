# 🛡️ Cyber Defacement Monitoring & WAF Log Analyzer

A full-stack Spring Boot security monitoring platform that continuously watches websites for unauthorized changes (defacement) and analyzes web server logs for common attack patterns (SQL Injection, XSS).

## Features

- **Real-time Defacement Detection** — SHA-256 hash comparison against a stored baseline, checked on a configurable interval
- **WAF Log Analyzer** — Regex-based detection of SQL Injection and XSS in Apache/Nginx-style access logs, with severity classification
- **Email Alerts** — Automatic SMTP notification the moment a defacement is detected
- **Screenshot Comparison** — Headless Chrome (Selenium) visual diff between baseline and current page state
- **IP Reputation Lookup** — Integration with AbuseIPDB to check attacker IP history
- **PDF Security Reports** — On-demand exportable report covering monitored sites, alerts, and attack logs
- **Authentication & RBAC** — Spring Security with BCrypt password hashing and role-based access (Admin/Analyst)
- **Live Dashboard** — Auto-refreshing console with threat feed, monitored sites, severity breakdown, and command palette
- **Dockerized** — Multi-container setup (app + MySQL) via Docker Compose, ready for one-command deployment

## Tech Stack

| Layer | Technology |
|---|---|
| Backend | Spring Boot 4.1.0, Java 21 |
| Database | MySQL 8, Spring Data JPA / Hibernate |
| Frontend | Thymeleaf, vanilla JS, CSS |
| Security | Spring Security, BCrypt |
| Testing | JUnit 5, Mockito |
| Browser Automation | Selenium, WebDriverManager |
| PDF Generation | iText7 |
| Containerization | Docker, Docker Compose |

## Architecture

The application follows a layered architecture (**Controller → Service → Repository**) across two independent subsystems:

1. **Defacement Monitor** — `@Scheduled` task polls registered websites, hashes the response body, and compares it to the last known-good baseline. A mismatch raises an alert and triggers an email notification. Per-site checks run via `@Async` so a slow site doesn't block the rest of the scan.
2. **WAF Log Analyzer** — Accepts raw access-log lines, extracts the request via regex, and screens it against signature patterns for SQLi and XSS. Matches are persisted with a severity rating.

## Getting Started

### Option 1: Docker (recommended)

```bash
docker compose up --build
```

The app will be available at `http://localhost:8080`. Default login: `admin` / `admin123`.

### Option 2: Local development

Requires Java 21, Maven, and a running MySQL instance.

```bash
./mvnw spring-boot:run
```

Configure `src/main/resources/application.properties` with your local MySQL credentials and (optionally) SMTP/AbuseIPDB credentials.

## API Endpoints

| Method | Endpoint | Description |
|---|---|---|
| GET/POST/PUT/DELETE | `/api/websites` | Website CRUD |
| POST | `/api/logs/analyze` | Submit a raw log line for analysis |
| GET | `/api/logs/attacks` | List detected attacks |
| GET | `/api/ip-check/{ip}` | Check IP reputation via AbuseIPDB |
| GET | `/reports/download` | Download PDF security report |
| POST/GET | `/api/screenshot/{id}/baseline`, `/api/screenshot/{id}/compare` | Visual defacement check |

## Testing

```bash
./mvnw test
```

Covers hash generation correctness and attack-pattern detection logic (SQLi/XSS) using JUnit 5 and Mockito.

## Author

**Ashish Gupta** — PIET24CS030