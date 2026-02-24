# 🌿 SpringMaster – Full Stack Spring Boot Learning Platform

## What's Included

### Backend (Spring Boot API)
- **Authentication**: JWT-based register/login
- **Progress Tracking**: Save completed lessons to H2/PostgreSQL
- **AI Chat Proxy**: Gemini API calls from server (keeps your key safe)
- **Sync**: Offline progress syncs to server on login

### Frontend
- **1024 lessons** across 20 modules (10 fully written, rest generated + AI-powered)
- **All lessons present** — placeholder lessons use AI to explain on demand
- **AI Tutor**: Only for questions, not for lesson content
- **Dark/Light mode**, sidebar, search, progress tracking
- **Server sync**: Progress saved to DB when logged in, localStorage when offline

---

## Quick Start

### 1. Start the Backend

```bash
cd backend
mvn spring-boot:run
```

The API starts at **http://localhost:8080**

H2 Console: http://localhost:8080/h2-console  
(JDBC URL: `jdbc:h2:file:./springmaster-db`, no password)

### 2. Open the Frontend

Just open `frontend/index.html` in your browser.

Or serve it with any static file server:
```bash
cd frontend
npx serve .
# Opens at http://localhost:3000
```

### 3. Configure AI (Optional)

Add to `backend/src/main/resources/application.properties`:
```properties
app.gemini.api-key=YOUR_FREE_KEY_HERE
```

Get a free key at: https://aistudio.google.com/app/apikey

Or users can enter their own key in the AI panel in the frontend.

---

## Switch to PostgreSQL (Production)

Replace H2 config in `application.properties`:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/springmaster
spring.datasource.username=postgres
spring.datasource.password=yourpassword
spring.datasource.driver-class-name=org.postgresql.Driver
spring.jpa.database-platform=org.hibernate.dialect.PostgreSQLDialect
spring.jpa.hibernate.ddl-auto=update
```

Add to `pom.xml`:
```xml
<dependency>
    <groupId>org.postgresql</groupId>
    <artifactId>postgresql</artifactId>
    <scope>runtime</scope>
</dependency>
```

---

## API Endpoints

| Method | URL | Auth | Description |
|--------|-----|------|-------------|
| POST | /api/auth/register | No | Create account |
| POST | /api/auth/login | No | Login, get JWT |
| GET | /api/auth/me | Yes | Current user info |
| GET | /api/progress | Yes | Get all completed lessons |
| POST | /api/progress/complete | Yes | Mark lesson as done |
| DELETE | /api/progress/{lessonId} | Yes | Unmark a lesson |
| POST | /api/progress/sync | Yes | Bulk sync offline progress |
| POST | /api/ai/chat | Yes | AI question (requires server Gemini key) |

---

## How Lessons Work

1. **Fully written lessons** (20+ across Setup, Core, REST, JPA, Security, Testing): have intro, key points, code example, tip, and quiz
2. **Placeholder lessons**: Show the topic title + an "Ask AI to explain" button → AI gives full explanation
3. **Every lesson** has a "Still confused? Ask AI" button at the bottom

## AI Tutor Usage

The AI is intentionally restricted to:
- Explaining concepts from lessons you're reading
- Answering interview questions in depth  
- Answering general Spring Boot questions

It does NOT generate the lesson content by default — all content is pre-loaded.

---

## Project Structure

```
springmaster/
├── backend/
│   ├── pom.xml
│   └── src/main/java/com/springmaster/
│       ├── SpringMasterApplication.java
│       ├── entity/          User.java, UserProgress.java
│       ├── repository/      UserRepository, UserProgressRepository
│       ├── controller/      AuthController, ProgressController, AiController
│       ├── security/        JwtUtil, SecurityConfig (+ JwtAuthFilter)
│       └── config/          AppConfig
└── frontend/
    └── index.html           (complete single-file app)
```
