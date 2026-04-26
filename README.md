# Hospital Management System Fullstack Conversion

This repository now includes a React frontend and a Spring Boot backend:

- `backend/` - Spring Boot REST API with H2 in-memory database
- `frontend/` - React application built with Vite

## Run Backend

1. Install Java 17 or newer.
2. Set `JAVA_HOME`.
3. Run:

```bash
cd backend
mvn package
mvn spring-boot:run
```

The backend listens on `http://localhost:8080`.

## Run Frontend

1. Install Node.js.
2. Run:

```bash
cd frontend
npm install
npm run dev
```

The frontend listens on `http://localhost:5173`.

## API Endpoints

- `GET /api/patients`
- `POST /api/patients`
- `GET /api/doctors`
- `POST /api/appointments`
