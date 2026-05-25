# Scheduled Macroeconomic News Aggregator & Fintech Terminal

A production-grade, multi-platform ecosystem designed to scrape, categorize, summarize, analyze, and distribute global macroeconomic events and financial news. The system consists of an asynchronous Python backend, a Next.js web trading dashboard, and an institutional-grade Kotlin Jetpack Compose Android application.

---

## 🏗️ System Architecture

The project leverages a modern, distributed architecture to handle high-frequency data ingestion, background job scheduling, AI processing, and real-time terminal synchronization.

```mermaid
graph TD
    %% External Data Sources
    subgraph Data Sources
        DS1[DailyFX Economic Calendars]
        DS2[Global RSS News Feeds]
    end

    %% Backend Stack
    subgraph Python Backend [FastAPI & Celery Stack]
        NGINX[Nginx Reverse Proxy & Rate Limiter] --> API[FastAPI REST API]
        
        API --> PG[(PostgreSQL Database)]
        API --> REDIS[(Redis Cache & Queue)]
        
        BEAT[Celery Beat Scheduler] --> WRK[Celery Workers]
        WRK --> PG
        WRK --> REDIS
        WRK --> GEMINI[Google Gemini AI SDK]
        WRK --> SMTP[SMTP Email Dispatcher]
    end
    
    %% Scraper Data Flows
    DS1 & DS2 --> WRK

    %% Clients Layer
    subgraph Client Applications
        WEB[Next.js Web Dashboard] -->|REST API & WS| NGINX
        
        subgraph Android App [Clean Architecture]
            MOB[Jetpack Compose UI] --> VM[ViewModels]
            VM --> UC[Use Cases]
            UC --> REPO[Repositories]
            REPO -->|Network API| NGINX
            REPO -->|Offline Cache| ROOM[(Room SQLite DB)]
        end
    end

    classDef database fill:#1e293b,stroke:#3b82f6,stroke-width:2px,color:#fff;
    classDef client fill:#0f172a,stroke:#10b981,stroke-width:2px,color:#fff;
    classDef engine fill:#020617,stroke:#6366f1,stroke-width:2px,color:#fff;
    
    class PG,REDIS,ROOM database;
    class WEB,MOB client;
    class API,WRK,GEMINI engine;
```

---

## 🛠️ Multi-Platform Stack & Directory Structure

```
News-Aggregator/
├── app/               # 🐍 Backend (FastAPI, Celery, PostgreSQL, Redis)
├── frontend/          # 🌐 Web Dashboard (Next.js, TypeScript, Recharts, Zustand)
├── android/           # 📱 Mobile Application (Kotlin, Jetpack Compose, Hilt, Room)
├── docker/            # 🐳 Container network configurations (Nginx proxy rules)
├── scripts/           # 🧪 Automated syntax and compilation checking scripts
└── docker-compose.yml # 🚀 Global multi-container deployment orchestration
```

### 1. Python Backend (`/app`)
- **FastAPI**: Async API framework with automated Swagger docs, security scopes, and rate-limiting.
- **PostgreSQL & SQLAlchemy 2.0**: Relational database storing countries, events, news, keywords, daily summaries, and subscriber watchlists.
- **Celery & Celery Beat**: Task broker scheduler for economic scrapers, sentiment analyzers, Gemini generators, and SMTP mail dispatches.
- **Google Gemini AI SDK**: Analyzes aggregated economic datasets to compile structured JSON macro briefings.
- **Scraper pipeline**: Extensible `BaseScraper` enforcing MD5 hashes for **idempotent releases** to prevent duplicated rows.

### 2. Next.js Web Dashboard (`/frontend`)
- **Next.js (App Router)** & **TypeScript**: High-performance UI utilizing React Server Components.
- **Tailwind CSS & Shadcn/UI**: Institutional dark-slate fintech theme.
- **Recharts**: Responsive multi-area volatility metrics and comparative currency line charts.
- **Zustand State Manager**: Direct control over watchlist preferences, times zones, and active filters.
- **Offline / Simulation Mode**: If the backend is unreachable, the frontend automatically falls back to a simulated in-memory database to allow immediate exploration of the terminal UI.

### 3. Android Mobile Application (`/android`)
- **Kotlin & Jetpack Compose**: Native Android UI following **Material Design 3** design tokens.
- **Clean Architecture + MVVM**: Strict separation between the Presentation layer (Compose & ViewModels), Domain layer (Pure Kotlin Models & Use Cases), and Data layer (Room & Retrofit APIs).
- **Dagger Hilt**: Modular dependency injection.
- **Local SQLite Room Caching**: Enables offline capabilities, storing cached events and articles with instant fallback when the backend API is offline.
- **Custom Canvas Charts**: Custom `VolatilityChart` (plots cubic bezier paths) and `EconomicImpactMeter` (radial stress gauge) written entirely using Compose Canvas.

---

## 🚀 Quick Start & Installation

### Option A: Local Containerized Deployment (Recommended)
This method boots up the **FastAPI Backend**, **Nginx Gateway**, **PostgreSQL**, **Redis**, **Mailhog SMTP Mock**, and the **Next.js Web Dashboard** simultaneously.

1. Clone this repository to your computer.
2. Configure environmental variables in the `.env` file (you can duplicate `.env.example`):
   ```bash
   GEMINI_API_KEY="your-gemini-api-key"
   ```
3. Boot up the docker stack:
   ```bash
   docker compose up --build -d
   ```
4. Verify active containers:
   ```bash
   docker compose ps
   ```

#### 🌐 Default Local Ports
- **Next.js Web Dashboard**: [http://localhost](http://localhost) (Routed via Nginx)
- **FastAPI Interactive Docs**: [http://localhost/docs](http://localhost/docs)
- **Mailhog Console**: [http://localhost:8025](http://localhost:8025) (Caches outgoing email bulletins)
- **PostgreSQL**: `localhost:5432` (User/Password: `postgres`/`postgres`)
- **Redis**: `localhost:6379`

---

### Option B: Standalone Web Frontend Setup
If you want to run the Next.js frontend in development mode on your host:
```bash
cd frontend
npm install
npm run dev
```
By default, the frontend runs on [http://localhost:3000](http://localhost:3000). If the backend is not running, it will automatically toggle to **Simulation Mode** (mock database).

---

### Option C: Standalone Android App Run
The Android project is structured as a standard Gradle build.

1. Open the `/android` directory inside **Android Studio**.
2. Sync the project with Gradle files.
3. Configure target emulators (Retrofit API calls route to `http://10.0.2.2:8000/api/v1` to bridge to the host machine's FastAPI server).
4. Click **Run** (`Shift + F10`).
*Note: If the emulator cannot establish connections to the host's backend, the App repository layer will fallback to local simulated datasets, displaying mock data.*

---

## 📁 Key API Endpoints

- **Economic Releases**: `GET /api/v1/events` (Supports country, impact, and date parameters).
- **Economic Scraper Trigger**: `POST /api/v1/events/trigger-scrape` (Header: `X-API-Key: admin-secret-api-key-for-triggering-jobs`).
- **Financial News**: `GET /api/v1/news` (Supports query keyword searches and sentiment parameters).
- **News Scraper Trigger**: `POST /api/v1/news/trigger-scrape` (Header: `X-API-Key`).
- **AI Summary**: `GET /api/v1/summaries/daily?summary_date=YYYY-MM-DD` (Fetches Gemini compiler summary outputs).
- **Email Subscribers**: `POST /api/v1/subscriptions` (Adds new email profiles and watches).

---

## 🧪 Syntax Verification Scripts

Before committing changes, run the python validation checkers to verify syntax integrity:

- **Check Python Backend Syntax**:
  ```bash
  py scripts/verify_syntax.py
  ```
- **Check Kotlin Android Syntax**:
  ```bash
  py scripts/verify_kotlin_syntax.py
  ```
