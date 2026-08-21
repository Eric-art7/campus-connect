# CampusConnect — Automatic Error Reporting Setup (Sentry)

This guide sets up **Sentry** for automatic error tracking and reporting across both the React frontend and Spring Boot backend.

## Why Sentry?
- **Free tier**: 5K errors/month, enough for development and testing
- **Both frontend & backend**: Unified error dashboard for the entire stack
- **Real-time alerts**: Get notified of crashes instantly
- **Source maps**: React errors show your original code, not minified
- **Performance monitoring**: Track API response times and slow transactions
- **User feedback**: Let users report issues directly from the app

---

## 1. Create a Sentry account and projects

### 1.1 Sign up
1. Go to [sentry.io](https://sentry.io) and create a free account
2. Create a new organization (e.g., "CampusConnect")

### 1.2 Create two projects
1. **Frontend (React)**: Platform = "React", Framework = "React"
   - Get your **Frontend DSN** (looks like `https://xxxxx@xxxxx.ingest.sentry.io/xxxxxx`)
2. **Backend (Java/Spring)**: Platform = "Java", Framework = "Spring Boot"
   - Get your **Backend DSN**

---

## 2. Frontend (React) Setup

### 2.1 Install Sentry SDK
```bash
cd frontend-react-ts
npm install @sentry/react @sentry/tracing
```

### 2.2 Initialize Sentry in `src/main.tsx`

Replace:
```typescript
import React from 'react'
import ReactDOM from 'react-dom/client'
import App from './App.tsx'
import './index.css'

ReactDOM.createRoot(document.getElementById('root')!).render(
  <React.StrictMode>
    <App />
  </React.StrictMode>,
)
```

With:
```typescript
import React from 'react'
import ReactDOM from 'react-dom/client'
import * as Sentry from "@sentry/react"
import { BrowserTracing } from "@sentry/tracing"
import App from './App.tsx'
import './index.css'

Sentry.init({
  dsn: import.meta.env.VITE_SENTRY_DSN || "",
  integrations: [
    new BrowserTracing(),
    new Sentry.Replay({
      maskAllText: true,
      blockAllMedia: true,
    }),
  ],
  tracesSampleRate: 1.0,
  replaysSessionSampleRate: 0.1,
  replaysOnErrorSampleRate: 1.0,
  environment: import.meta.env.MODE,
})

const sentryReactRouterIntegration = Sentry.reactRouterV6Instrumentation(
  window.history
)

ReactDOM.createRoot(document.getElementById('root')!).render(
  <React.StrictMode>
    <Sentry.ErrorBoundary fallback={<p>An error occurred in the app</p>}>
      <App />
    </Sentry.ErrorBoundary>
  </React.StrictMode>,
)
```

### 2.3 Wrap your Router with Sentry
In `src/App.tsx`, update your router setup:
```typescript
import * as Sentry from "@sentry/react"
import { BrowserRouter, Routes, Route } from "react-router-dom"

const SentryRoutes = Sentry.withSentryRouting(Routes)

export default function App() {
  return (
    <BrowserRouter>
      <SentryRoutes>
        {/* Your routes here */}
      </SentryRoutes>
    </BrowserRouter>
  )
}
```

### 2.4 Add environment variable
Create or update `.env.local`:
```
VITE_SENTRY_DSN=https://xxxxx@xxxxx.ingest.sentry.io/xxxxxx
```
Replace with your actual Frontend DSN from step 1.2.

---

## 3. Backend (Spring Boot) Setup

### 3.1 Add Sentry dependency
In `backend-spring/pom.xml`, add this to `<dependencies>`:
```xml
<!-- Sentry error tracking -->
<dependency>
    <groupId>io.sentry</groupId>
    <artifactId>sentry-spring-boot-starter</artifactId>
    <version>7.8.0</version>
</dependency>
<dependency>
    <groupId>io.sentry</groupId>
    <artifactId>sentry-logback</artifactId>
    <version>7.8.0</version>
</dependency>
```

Then run:
```bash
mvn clean install
```

### 3.2 Configure Sentry
Add this to `backend-spring/src/main/resources/application.yml`:
```yaml
sentry:
  dsn: ${SENTRY_DSN:}
  traces-sample-rate: 1.0
  profiles:
    active: ${SPRING_PROFILES_ACTIVE:dev}
  environment: ${SPRING_PROFILES_ACTIVE:dev}
  server-name: campusconnect-backend
  attach-stacktrace: true
  max-breadcrumbs: 100
```

### 3.3 Set the environment variable
In your `.vscode/launch.json` or terminal export, add:
```bash
export SENTRY_DSN=https://xxxxx@xxxxx.ingest.sentry.io/xxxxxx
```
Replace with your actual Backend DSN from step 1.2.

Or in `launch.json`:
```json
"env": {
  "SENTRY_DSN": "https://xxxxx@xxxxx.ingest.sentry.io/xxxxxx",
  ...
}
```

### 3.4 Add Sentry Logback configuration
Create `backend-spring/src/main/resources/logback-spring.xml`:
```xml
<?xml version="1.0" encoding="UTF-8"?>
<configuration>
  <include resource="org/springframework/boot/logging/logback/defaults.xml" />
  <property name="LOG_FILE" value="${LOG_FILE:-${LOG_PATH:-${LOG_TEMP:-${java.io.tmpdir:-/tmp}}/}spring.log}"/>
  <include resource="org/springframework/boot/logging/logback/console-appender.xml" />

  <!-- Sentry appender -->
  <appender name="SENTRY" class="io.sentry.logback.SentryAppender">
    <options>
      <minimumEventLevel>WARN</minimumEventLevel>
      <minimumBreadcrumbLevel>INFO</minimumBreadcrumbLevel>
    </options>
  </appender>

  <root level="INFO">
    <appender-ref ref="CONSOLE" />
    <appender-ref ref="SENTRY" />
  </root>
</configuration>
```

---

## 4. Testing Sentry Integration

### Frontend test
In React, trigger a test error:
```typescript
<button onClick={() => {
  throw new Error("Test Sentry error from React!")
}}>
  Trigger Sentry Error
</button>
```

Click it, and check your Sentry dashboard — the error should appear within 10 seconds.

### Backend test
Add a test endpoint in `AuthController.java`:
```java
@GetMapping("/test-error")
public ResponseEntity<?> testError() {
    throw new RuntimeException("Test Sentry error from Spring Boot!");
}
```

Call it:
```bash
curl http://localhost:8080/api/auth/test-error
```

Check Sentry — the error should appear.

---

## 5. Production considerations

- **Remove test endpoints** before deploying (`/test-error`, etc.)
- **Source maps for React**: In production, upload source maps to Sentry so errors show your real code:
  ```bash
  npm install --save-dev @sentry/cli
  # Then add a postbuild step in package.json to upload
  ```
- **Sensitive data**: Configure Sentry's "Before Send" to strip passwords, tokens, PII
- **Sampling**: In production, reduce `tracesSampleRate` from 1.0 to 0.1 to save quota
- **Alerts**: Set up Sentry notifications (email, Slack, etc.) for Errors and Performance issues

---

## 6. Monitoring & Alerts

Once errors start coming in:
1. **Sentry Dashboard** → Alerts tab → create alert rules (e.g., "notify Slack on 10+ errors in 5 min")
2. **Integrations** → connect Slack, Discord, or email
3. **Releases** → tag your deployments (e.g., v0.1.0) so you can track which release introduced a bug

---

## Resources
- [Sentry React docs](https://docs.sentry.io/platforms/javascript/guides/react/)
- [Sentry Spring Boot docs](https://docs.sentry.io/platforms/java/guides/spring-boot/)
- [Sentry Dashboard](https://sentry.io/)
