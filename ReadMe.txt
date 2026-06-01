# Job Board API

## Domain

This is a job-posting platform REST API built with Spring Boot. Companies publish
job vacancies as postings, candidates register and submit applications, and
recruiters track the hiring pipeline by moving applications through status
transitions (PENDING → SHORTLIST → HIRED / REJECTED). The system manages three
core resources — job postings, candidates, and applications — and enforces
recruitment business rules such as preventing duplicate active applications and
blocking submissions to closed postings.

# How to run

```bash
./mvnw spring-boot:run


The application starts on **http://localhost:8080**

- Swagger UI: http://localhost:8080/swagger-ui.html
- H2 Console:  http://localhost:8080/h2-console
  (JDBC URL: `jdbc:h2:mem:jobboarddb`, username: `sa`, password: empty)

## API Key

Every request requires the header:

X-API-Key: demo-key-2026


## Example curl commands

### Create a candidate
```bash
curl -X POST http://localhost:8080/api/candidates \
  -H "X-API-Key: demo-key-2026" \
  -H "Content-Type: application/json" \
  -d '{
    "fullName": "Ana Petrovic",
    "email": "ana@example.com",
    "phone": "+38971234567",
    "resumeUrl": "https://example.com/resume/ana"
  }'
```

### Create a job posting
```bash
curl -X POST http://localhost:8080/api/postings \
  -H "X-API-Key: demo-key-2026" \
  -H "Content-Type: application/json" \
  -d '{
    "title": "Junior Java Developer",
    "companyId": 7,
    "companyName": "Acme Corp",
    "location": "Remote · EU",
    "seniority": "JUNIOR",
    "description": "Join our platform team.",
    "tags": ["spring-boot", "rest", "jpa"]
  }'
```

### Read a posting by ID
```bash
curl http://localhost:8080/api/postings/1 \
  -H "X-API-Key: demo-key-2026"
```

### Submit an application
```bash
curl -X POST http://localhost:8080/api/postings/1/applications \
  -H "X-API-Key: demo-key-2026" \
  -H "Content-Type: application/json" \
  -d '{
    "candidateId": 1,
    "coverLetter": "I am excited to apply for this role."
  }'
```

### Update — move application to shortlist
```bash
curl -X PATCH http://localhost:8080/api/applications/1/status \
  -H "X-API-Key: demo-key-2026" \
  -H "Content-Type: application/json" \
  -d '{"status": "SHORTLIST", "note": "Strong technical background."}'
```

### Update — close a job posting
```bash
curl -X PATCH http://localhost:8080/api/postings/1/close \
  -H "X-API-Key: demo-key-2026"
```

### Delete a candidate (soft delete)
```bash
curl -X DELETE http://localhost:8080/api/candidates/1 \
  -H "X-API-Key: demo-key-2026"
```

### Report — applications per posting grouped by status
```bash
curl http://localhost:8080/api/reports/applications-by-posting \
  -H "X-API-Key: demo-key-2026"
```

## Business invariant

A candidate may submit at most one active application per job posting;
submitting a second application while the first is in status PENDING or
SHORTLIST is forbidden and returns 409 Conflict.

## How the invariant is enforced

The check is implemented as an application-layer guard inside
`ApplicationService.submitApplication()`. Before inserting a new application,
the service calls `ApplicationRepository.existsActiveApplication(postingId, candidateId)`,
which executes a single JPQL COUNT query filtering on status IN (PENDING, SHORTLIST)
and deletedAt IS NULL. The definition of "active" — statuses PENDING and SHORTLIST
— is declared once in the `ApplicationStatus.isActive()` method and reused
everywhere, ensuring the rule is never duplicated. The entire method runs inside
a `@Transactional` boundary so concurrent requests cannot both pass the check
and both insert. If the check fails, a `BusinessRuleException` is thrown, which
the `GlobalExceptionHandler` maps to 409 Conflict with a descriptive message.