# Internship Management System — Backend

A Spring Boot REST API for managing student internships. It connects three kinds of users:

- **Students** build a CV profile, browse and apply for internships, get AI-ranked recommendations, and keep weekly work logs.
- **Companies** publish internships, review applications, and grade students' weekly logs.
- **Faculty** oversee the process: approve companies, import students from CSV, and track who is enrolled where.

The API is consumed by an Angular frontend running on `http://localhost:4200`.

## Tech stack

| Area | Technology |
|---|---|
| Language / runtime | Java 17 |
| Framework | Spring Boot 4 (Web MVC, Data JPA, Security, Validation) |
| Database | MySQL (Hibernate, `ddl-auto=update`) |
| Auth | Stateless JWT (jjwt 0.11.5), BCrypt password hashing |
| AI recommendations | Google Gemini API (`gemini-1.5-flash`) |
| PDF generation | OpenHTMLtoPDF (Europass-style CV export) |
| CSV import | Apache Commons CSV |
| Build / packaging | Maven wrapper, packaged as a WAR (runs embedded or on external Tomcat) |

## Getting started

### Prerequisites

- JDK 17+
- MySQL 8 running on `localhost:3306`
- A Google Gemini API key (only needed for recommendations)

### Configuration

Settings live in `src/main/resources/application.properties`, which holds no secrets. Put them in `src/main/resources/application-local.properties`: it's gitignored, and you can copy it from `application-local.properties.example`. You can also use environment variables:

| Property | Env variable | Notes |
|---|---|---|
| `spring.datasource.password` | `DB_PASSWORD` | the username defaults to `root` (`DB_USERNAME`) |
| `jwt.secret` | `JWT_SECRET` | **required**, at least 32 characters (`openssl rand -base64 48`) |
| `gemini.api.key` | `GEMINI_API_KEY` | optional; without it `/recommendations` returns 503 |
| `gemini.model` | `GEMINI_MODEL` | defaults to `gemini-3.5-flash-lite` |
| `app.cors.allowed-origins` | `CORS_ALLOWED_ORIGINS` | defaults to `http://localhost:4200` |

**Database schema.** Create the schema with `../database.sql`. If you run MariaDB, Hibernate's `ddl-auto=update` doesn't run: MySQL Connector/J can't read MariaDB's metadata, so it can't create or alter tables. To add the unique constraint on applications to an existing database, run:

```sql
ALTER TABLE applications ADD CONSTRAINT uk_application_student_internship UNIQUE (student_id, internship_id);
```

### Run

```bash
./mvnw spring-boot:run
```

The API starts on `http://localhost:8080`.

### Build a WAR

```bash
./mvnw clean package
# target/Project-0.0.1-SNAPSHOT.war
```

### Tests

```bash
./mvnw test
```

So far the suite contains only the default context-load test.

## Authentication

1. Create the first faculty account with `POST /api/auth/register-faculty`. This endpoint is open only while no faculty account exists. After that it needs a faculty token. Companies can sign up with `/register-company`, but they can't log in until faculty approves them. Faculty creates students or imports them from CSV.
2. `POST /api/auth/login` with `{ "email", "password" }` returns a JWT.
3. Send the token on every other request:
   ```
   Authorization: Bearer <token>
   ```

The token carries the user's email, role (`STUDENT`, `COMPANY`, `FACULTY`), and `entityId` (the ID of their student, company, or faculty record). Tokens expire after 24 hours. Endpoints such as `/student`, `/company`, `/details`, and `/my-logs` work out who the caller is from the token, so they take no ID parameter. A missing or expired token returns **401**. A valid token without permission returns **403**. On top of the role checks, the server checks ownership: a company can only manage its own internships, applications and logs, and a student only sees their own data.

These routes are public: `/api/auth/**`, `/api/rss/**`, `/uploads/**`. Every other route needs a valid token. Role restrictions use `@PreAuthorize` and appear in the **Role** column below. `any` means any authenticated user.

## Domain model

```
User (email, password hash, role)
 ├── Student ── CV fields: skills, interests, education, work experience, photo
 ├── Company ── name, description, address, isApproved
 │     └── Internship ── title, description, technologies, requirements, dates, isActive
 └── Faculty ── name, department, phone

Application      Student → Internship, status: PENDING | ACCEPTED | REJECTED
DailyLog         Student + Internship, week number, activity, hours, company comment, grade
AiRecommendation Student → Internship, compatibility score (0–1), reasoning
```

## API reference

### Auth — `/api/auth`
| Method | Path | Description |
|---|---|---|
| POST | `/register-student` | Register a student |
| POST | `/register-company` | Register a company (unapproved until faculty approves it) |
| POST | `/register-faculty` | Register a faculty member |
| POST | `/login` | Log in and receive a JWT |
| POST | `/change-password` | Change your own password |

### Students — `/api/students`
| Method | Path | Role | Description |
|---|---|---|---|
| GET | `/` | FACULTY | List all students |
| GET | `/{id}` | FACULTY | Get a student by ID |
| GET | `/student-details` | STUDENT | Get the current student's profile |
| GET | `/enrolled` | FACULTY | List students with accepted applications |
| POST | `/` | FACULTY | Create a student |
| PUT | `/{id}` | FACULTY | Update a student (only the fields sent) |
| DELETE | `/{id}` | FACULTY | Delete a student with their applications, logs and account |
| POST | `/import` | FACULTY | Bulk-import students (`Content-Type: text/csv`) |
| PATCH | `/cv` | STUDENT | Update the current student's CV fields |
| PATCH | `/profile-image` | STUDENT | Upload a profile photo (multipart) |
| GET | `/cv/download/{studentId}` | the student, FACULTY, or a COMPANY they applied to | Download the student's CV as a Europass-style PDF |

The CSV import expects this header:
```csv
email,password,firstName,lastName
```

### Companies — `/api/companies`
| Method | Path | Role | Description |
|---|---|---|---|
| GET | `/` | FACULTY | List all companies |
| GET | `/details` | COMPANY | Get the current company's profile |
| POST | `/` | FACULTY | Create a company |
| PATCH | `/{id}/toggle-approval` | FACULTY | Approve or revoke a company |

### Faculty — `/api/faculties`
| Method | Path | Role | Description |
|---|---|---|---|
| GET | `/details` | FACULTY | Get the current faculty member's profile |

### Internships — `/api/internships`
| Method | Path | Role | Description |
|---|---|---|---|
| GET | `/` | any | List all internships |
| GET | `/{internshipId}` | any | Get one internship |
| GET | `/available` | STUDENT | List internships the current student can apply to |
| GET | `/company` | COMPANY | List the current company's internships |
| GET | `/company/{companyId}` | any | List one company's internships |
| GET | `/recommendations` | STUDENT | Get the top 5 AI-ranked internships for the current student |
| POST | `/` | COMPANY | Create an internship for the current company |
| PUT | `/{id}` | owning COMPANY | Update an internship |
| DELETE | `/{id}` | owning COMPANY | Delete an internship with its applications and logs |

### Applications — `/api/applications`
| Method | Path | Role | Description |
|---|---|---|---|
| POST | `/apply` | STUDENT | Apply for an internship (409 if already applied) |
| GET | `/` | FACULTY | List all applications |
| GET | `/student` | STUDENT | List the current student's applications |
| GET | `/student/enrolled` | STUDENT | List the current student's accepted internships |
| GET | `/company` | COMPANY | List applications to the current company's internships |
| GET | `/internship/{internshipId}` | owning COMPANY, FACULTY | List applications for one internship |
| GET | `/{applicationId}/details` | owning COMPANY, FACULTY, the applicant | Get application details with the student's profile |
| PUT | `/{applicationId}/status` | owning COMPANY | Accept or reject an application |

### Daily logs — `/api/logs`
| Method | Path | Role | Description |
|---|---|---|---|
| GET | `/students/{studentId}/internships/{internshipId}` | the student, owning COMPANY, FACULTY | Get a student's logs for an internship |
| GET | `/my-logs/{internshipId}` | STUDENT | Get your own logs |
| POST | `/internship/{internshipId}` | STUDENT | Submit a weekly log (accepted internships only) |
| PUT | `/{logId}/assess` | owning COMPANY | Comment on and grade a log (1–10; 0 or null means no grade) |

### RSS — `/api/rss` (public)
| Method | Path | Description |
|---|---|---|
| GET | `/internships` | RSS 2.0 feed of internships |

## How the main features work

**AI recommendations.** `AiRecommendationService` sends the student's skills, interests, education, and work experience to Gemini, together with every active internship. Gemini returns a JSON array of `{internshipId, score, reasoning}`. The service saves each result as an `AiRecommendation` and returns the five highest scores.

**CV PDF.** `PdfService` fills an HTML template with the student's profile and photo, then renders it to PDF with OpenHTMLtoPDF.

**File uploads.** Profile photos are written to `uploads/cv_images/`, relative to the working directory. They are served publicly at `/uploads/**` (see `config/WebConfig.java`).

## Project structure

```
src/main/java/net/etfbl/Project/
├── config/        Static resource mapping for uploads
├── controller/    REST endpoints
├── dto/           Request and response objects
├── model/         JPA entities and enums
├── repository/    Spring Data JPA repositories
├── security/      JWT filter, token utility, security config
└── services/      Business logic, Gemini integration, PDF and CSV handling
```

## Known issues / TODO

- **Old secrets are in git history.** The first commit contains the DB password and the old JWT key. The JWT key has been replaced, so the old one is useless. If the repo is public, change the DB password.
- **MariaDB and `ddl-auto`.** See the Database schema note above. Switching to the MariaDB JDBC driver (`org.mariadb.jdbc:mariadb-java-client`) would fix it.
- **Recommendations are not cached.** Each call to `/recommendations` queries Gemini again. The previous results are replaced, so rows don't pile up.
- **Tests are minimal.** There's only the context-load test, and it needs a database and `jwt.secret`.
