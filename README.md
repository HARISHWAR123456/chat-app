# Chat App

A containerized real-time chat application orchestrated with Docker Compose, fronted by an Nginx reverse proxy handling TLS termination, load balancing, rate limiting, and WebSocket traffic.

---

## Architecture Overview

- **Multi-stage Docker builds:** All services use multi-stage `Dockerfile` definitions, so you do not need to build `.jar` or `dist/` artifacts manually before running Compose.
- **Load balancing & failover:** `compose.yaml` defines **two Spring Boot backend instances** (`backend-1`, `backend-2`) for load balancing and backend failover, alongside a **single Node.js service** (`node`) and the **frontend** (`frontend`).
- **Port mapping:**
  - **Nginx container:** Listens on `80` (HTTP) and `443` (HTTPS).
  - **Host (Ubuntu) exposed ports:** `8085` and `8443` are exposed on the Ubuntu machine as configured in `compose.yaml`.
- **TLS / SSL:** Configured with a **self-signed certificate** for initial setup and TLS 1.3; can be swapped for a CA-issued (real) certificate later without changing the overall structure.

---

## Nginx Features

- **Reverse proxy** routing traffic across services
- **Frontend static file serving**
- **Static asset caching**
- **Load balancing** across two Spring Boot instances
- **Backend failover** when an upstream instance is unavailable
- **Rate limiting**
- **WebSocket proxying** for real-time messaging
- **HTTPS with TLS 1.3**
- **HTTP to HTTPS redirection**

---

## Getting Started

### 1. Prepare TLS Certificates (Do Not Commit to Git)

Place your SSL certificate and private key in the expected mount directory before starting the stack. in the frontend folder ,and folder named certs

> **Security Note:** Never push SSL certificates or private keys (`.pem`, `.crt`, `.key`, etc.) to Git. Make sure they are covered by `.gitignore`.

### 2. Build and Start Services

Run `docker compose up` with `--build` so Docker compiles the application stages automatically:

```bash
docker compose up -d --build backend-1 backend-2 node frontend