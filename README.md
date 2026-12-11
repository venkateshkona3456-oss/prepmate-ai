# PrepMate AI — Placement Preparation Platform

A complete, modern, responsive AI-powered Placement Preparation Website built with **React.js**, **Java Spring Boot**, **MySQL**, and **Google Gemini API** (free tier).

## Features
1. **Student Registration & Login** — Secure JWT authentication with BCrypt password hashing.
2. **Student Dashboard** — Personalized readiness score, daily streak, quick actions, and recent activity.
3. **Aptitude Practice** — Quantitative, Logical Reasoning, and Verbal Ability MCQs with timer, explanations, and score tracking.
4. **Java, Python & SQL Coding Practice** — Interactive code editor, test cases, hints, and AI code review/evaluation.
5. **AI Mock Interview** — Role-based & company-specific HR/Technical interview simulation powered by Google Gemini API with real-time feedback.
6. **AI Resume Analyzer** — Paste or upload resume text + target role to get ATS score, skill gap analysis, and actionable improvements.
7. **Company-Wise Placement Prep** — Dedicated preparation tracks for **TCS (NQT)**, **Infosys (SP/DSE/SE)**, and **Accenture** with exam patterns, PYQs, and checklists.
8. **AI Career Guidance** — Interactive AI mentor for career roadmaps, skill recommendations, and placement strategy.
9. **Daily Learning Tasks** — Curated & custom daily goals with streak tracking.
10. **Progress Tracking** — Topic-wise mastery, accuracy trends, coding stats, and interview readiness analytics.

## Project Structure
```
PlaceprepApp/
├── frontend/          # React.js (Vite) responsive web application
├── backend/           # Java Spring Boot REST API + Spring Security + Gemini integration
├── database/          # MySQL schema.sql & seed.sql
├── .env.example       # Environment variable template (never commit real keys!)
└── README.md
```

## Quick Start

### 1. Environment Variables
Copy `.env.example` to `.env` (or set system environment variables):
- `DB_URL=jdbc:mysql://localhost:3306/prepmate_ai?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC`
- `DB_USERNAME=root`
- `DB_PASSWORD=your_mysql_password`
- `JWT_SECRET=your_256_bit_base64_or_long_secret_key`
- `GEMINI_API_KEY=your_google_gemini_api_key` (Free tier from Google AI Studio)

### 2. Database Setup (MySQL)
```sql
CREATE DATABASE IF NOT EXISTS prepmate_ai;
USE prepmate_ai;
SOURCE database/schema.sql;
SOURCE database/seed.sql;
```

### 3. Backend (Spring Boot)
```bash
cd backend
mvn spring-boot:run
```
Runs on `http://localhost:8080`.

### 4. Frontend (React.js)
```bash
cd frontend
npm install
npm run dev
```
Runs on `http://localhost:5173`.
