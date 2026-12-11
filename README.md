<div align="center">
  <img src="./syncfit-banner.svg" alt="SyncFit banner" width="100%" />

# SyncFit

**A university job and internship platform that connects students with opportunities**

[![Java](https://img.shields.io/badge/Java-23-orange?logo=openjdk&logoColor=white)](https://openjdk.org/)
[![JavaFX](https://img.shields.io/badge/JavaFX-25-5382A1?logo=java&logoColor=white)](https://openjfx.io/)
[![Next.js](https://img.shields.io/badge/Next.js-16-black?logo=nextdotjs&logoColor=white)](https://nextjs.org/)
[![MongoDB](https://img.shields.io/badge/MongoDB-Mongoose-47A248?logo=mongodb&logoColor=white)](https://www.mongodb.com/)
[![Maven](https://img.shields.io/badge/Maven-Build-C71A36?logo=apachemaven&logoColor=white)](https://maven.apache.org/)

</div>

## Overview

SyncFit is an academic project for Daffodil International University that helps university students discover part-time jobs and internships. It provides a JavaFX desktop client and a Next.js REST API, with separate experiences for students and employers.

## Key Features

- Account registration and login
- Student profile management
- Job and internship search
- Job posting and management
- Saved jobs
- Job applications with cover letters and resume links
- Applicant review
- Application status updates
- JWT and HTTP-only cookie authentication
- MongoDB-backed persistent data

## System Architecture

```text
JavaFX Desktop Application
        |
        | HTTPS / REST API
        v
Next.js API Routes
        |
        | Mongoose
        v
MongoDB
```

The JavaFX client consumes the versioned API at `/api/v1`. The Next.js backend validates requests, manages authentication sessions, and stores users, jobs, saved jobs, and applications in MongoDB.

## Technology Stack

| Component | Technology |
| --- | --- |
| Desktop client | Java 23, JavaFX 25 |
| Desktop build | Apache Maven |
| JSON processing | Gson |
| Backend | Next.js 16, JavaScript |
| API | Next.js App Router REST routes |
| Database | MongoDB |
| Database access | Mongoose |
| Authentication | JWT, bcrypt, HTTP-only cookies |
| Testing | JUnit Jupiter, Maven Surefire |

## Project Structure

```text
SyncFit/
├── frontend/                 # JavaFX desktop application
│   ├── pom.xml
│   └── src/
│       └── main/
│           ├── java/com/syncfit/
│           └── resources/
├── backend/                  # Next.js REST API
│   ├── src/
│   │   ├── app/api/v1/
│   │   ├── lib/
│   │   └── models/
│   ├── package.json
│   └── .env.example
├── CONTRIBUTING.md
├── LICENSE
└── README.md
```

## Getting Started

### Prerequisites

- Java JDK 23 or later
- Apache Maven 3.9 or later
- Node.js 20 or later
- npm
- MongoDB locally or a hosted MongoDB connection
- Git

### 1. Clone the Repository

```bash
git clone https://github.com/nosibbiswas22/SyncFit.git
cd SyncFit
```

### 2. Configure the Backend

```bash
cd backend
npm install
cp .env.example .env.local
```

Set the following variables in `backend/.env.local`:

| Variable | Required | Description |
| --- | --- | --- |
| `MONGODB_URI` | Yes | MongoDB connection string |
| `JWT_SECRET` | Yes | Long, random secret used to sign session tokens |
| `SESSION_DAYS` | No | Session lifetime in days; defaults to `7` |

Example:

```dotenv
MONGODB_URI=mongodb://127.0.0.1:27017/syncfit
JWT_SECRET=replace-with-a-long-random-secret
SESSION_DAYS=7
```

Start the backend:

```bash
npm run dev
```

The API is available at `http://localhost:3000/api/v1`.

### 3. Run the JavaFX Client

Open a second terminal from the repository root:

```bash
cd frontend
mvn javafx:run
```

By default, the desktop client uses `https://syncfitbd.vercel.app/api/v1/`. To use the local backend, set `SYNCFIT_API_URL` or the `syncfit.api.baseUrl` JVM system property.

**Windows PowerShell**

```powershell
$env:SYNCFIT_API_URL="http://localhost:3000/api/v1/"
mvn javafx:run
```

**Maven system property**

```bash
mvn javafx:run -Dsyncfit.api.baseUrl=http://localhost:3000/api/v1/
```

## API Reference

All API routes are under `/api/v1`.

| Method | Endpoint | Description | Authentication |
| --- | --- | --- | --- |
| `POST` | `/auth/signup` | Register a user | No |
| `POST` | `/auth/login` | Create an authenticated session | No |
| `POST` | `/auth/logout` | End the current session | Yes |
| `GET` | `/users/me` | Get the signed-in user profile | Yes |
| `PATCH` | `/users/me` | Update the signed-in user profile | Yes |
| `GET` | `/jobs` | List available jobs | No |
| `POST` | `/jobs` | Create a job | Yes |
| `GET` | `/users/me/jobs` | List jobs posted by the user | Yes |
| `GET` | `/users/me/saved-jobs` | List saved jobs | Yes |
| `PUT` | `/users/me/saved-jobs/{jobId}` | Save a job | Yes |
| `DELETE` | `/users/me/saved-jobs/{jobId}` | Remove a saved job | Yes |
| `GET` | `/users/me/applications` | List applications submitted by the user | Yes |
| `POST` | `/jobs/{jobId}/applications` | Submit a job application | Yes |
| `GET` | `/jobs/{jobId}/applications` | List applications for a job | Yes |
| `PATCH` | `/applications/{applicationId}/status` | Accept or reject an application | Yes |

Protected routes accept a Bearer token or the `syncfit_token` HTTP-only cookie.

## Development

### Backend

```bash
cd backend
npm run dev
npm run lint
npm run build
```

### Frontend

```bash
cd frontend
mvn clean compile
mvn test
mvn javafx:run
```

## Testing

Run the JavaFX test suite from the `frontend` directory:

```bash
mvn test
```

Run backend lint and production build checks from the `backend` directory:

```bash
npm run lint
npm run build
```

## Security

- Never commit environment files or credentials.
- Use a strong, unique `JWT_SECRET`.
- Keep production database credentials private.
- Do not use production data for development testing.
- Authentication sessions are stored in MongoDB and expire according to `SESSION_DAYS`.

## Contributing

SyncFit is a public academic repository. Direct write access is limited to approved GitHub collaborators.

Please read [CONTRIBUTING.md](CONTRIBUTING.md) for the contribution workflow, branch naming rules, commit conventions, and pull request requirements.

## Team

**Section:** 69_I1  
**Institution:** Daffodil International University

| Role | Student ID | Name | GitHub |
| --- | --- | --- | --- |
| Team Lead | 252-15-887 | Nosib Biswas | [@nosibbiswas22](https://github.com/nosibbiswas22) |
| Member | 252-15-042 | Shakib Hossen | [@arshakib42](https://github.com/arshakib42) |
| Member | 252-15-476 | Abrar Arham Ann | [@abrararham476](https://github.com/abrararham476) |
| Member | 252-15-551 | Addoito Basak Rajkumar | [@rajkumarbasak565](https://github.com/rajkumarbasak565) |
| Member | 252-15-542 | Ovi Musully | [@ovimusully](https://github.com/ovimusully) |

## License

This project is licensed under the terms described in [LICENSE](LICENSE).
