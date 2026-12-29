# KYC (Know Your Candidate) - Backend

Spring Boot backend for the Verified Skill & Project Portfolio Platform.

- Backend: Spring Boot on `http://localhost:8080`
- Database: PostgreSQL (runs in Docker)

---

## 1. Prerequisites

Please install these before starting:

1. **Docker Desktop** - https://www.docker.com/products/docker-desktop/
   (Open Docker Desktop and make sure it is running before the next steps)
2. **Java** (17 or 21)
3. **IntelliJ IDEA**
4. **Git**

Check that Docker works:

```bash
docker --version
```

---

## 2. Running the Database

From the project root (where `compose.yaml` is), run:

```bash
docker compose up
```

To run it in the background:

```bash
docker compose up -d
```

To stop it:

```bash
docker compose down
```

> Your data is kept in a Docker volume, so it is not lost when you stop the container.

### Database credentials (same for everyone)

Everyone on the team uses the **same database name, username and password**. Do not change them in your local copy.

| Setting  | Value        |
|----------|--------------|
| Host     | `localhost`  |
| Port     | `5432`       |
| Database | `kyc_db`     |
| Username | `kyc_user`   |
| Password | `kyc_pass123`|

(These must match what is written in `compose.yaml`.)

---

## 3. Run the Backend

The PostgreSQL connection is configured in `application.properties`. Start the database, then run Spring Boot:

```bash
docker compose up -d
./mvnw spring-boot:run
```

Hibernate creates/updates the module tables at startup. The skill catalog is seeded automatically.

---

## 4. Student Profile, Skills, and Projects APIs

These are modules inside this Spring Boot application and use the same PostgreSQL database; they are not separate services.

During development, send `X-User-Id: <user id>` on student-owned requests. Auth is not implemented yet, so the shared Auth module must create a `student_profiles` row for each student before these endpoints can be used. The skill catalog (`GET /api/skills`) does not require the header.

| Method | URL | Purpose |
|---|---|---|
| GET, PUT | `/api/student/profile` | Read/update your profile |
| GET, PUT | `/api/student/education` | Read/save education details |
| GET, POST, DELETE | `/api/student/feedback[/{id}]` | Manage feedback links and notes |
| GET | `/api/student/dashboard` | Profile completion and verification counts |
| GET | `/api/skills` | List the seeded skill catalog |
| GET, POST | `/api/student/skills` | List/add your skills |
| PUT, DELETE | `/api/student/skills/{id}` | Update/remove your skill |
| GET, POST | `/api/student/projects` | List/create your projects |
| GET, PUT, DELETE | `/api/student/projects/{id}` | Read/update/delete your project |

Example profile update:

```http
PUT /api/student/profile
X-User-Id: 12
Content-Type: application/json
```

```json
{
  "phone": "9999999999",
  "college": "ABC College",
  "course": "B.Tech CSE",
  "batchYear": 2027,
  "bio": "Computer science student",
  "githubUrl": "https://github.com/student",
  "linkedinUrl": "https://linkedin.com/in/student"
}
```

The response contains the same profile fields plus its database ID and the linked user ID:

```json
{
  "id": 8,
  "userId": 12,
  "phone": "9999999999",
  "college": "ABC College",
  "course": "B.Tech CSE",
  "batchYear": 2027,
  "bio": "Computer science student",
  "githubUrl": "https://github.com/student",
  "linkedinUrl": "https://linkedin.com/in/student",
  "photoKey": null
}
```

Create a project with skill IDs returned by `GET /api/skills`:

```json
{
  "title": "KYC Portal",
  "description": "Verified skill and project portfolio",
  "techStack": "Spring Boot, React",
  "skillIds": [1, 3],
  "githubUrl": "https://github.com/student/kyc-portal",
  "liveUrl": "https://example.com",
  "startDate": "2026-08-01",
  "endDate": "2026-11-30",
  "teamMembers": "A, B"
}
```

The project response includes the linked skill objects and verification status:

```json
{
  "id": 31,
  "title": "KYC Portal",
  "description": "Verified skill and project portfolio",
  "techStack": "Spring Boot, React",
  "skills": [
    { "id": 1, "name": "Java", "category": "LANGUAGE" }
  ],
  "githubUrl": "https://github.com/student/kyc-portal",
  "liveUrl": "https://example.com",
  "startDate": "2026-08-01",
  "endDate": "2026-11-30",
  "teamMembers": "A, B",
  "status": "PENDING"
}
```

Responses use DTOs and verification statuses (`PENDING`, `VERIFIED`, `REJECTED`). Updating a skill level, education details, or project resets its status to `PENDING`. A student can access only their own profile, skills, projects, and feedback. Validation errors and missing/duplicate resources use the common `{ "timestamp", "status", "message" }` response shape.

## 5. Git Workflow

**Never push directly to `main`.** Always work in your own branch.

### Step 1: Create your own branch (one time)

Name the branch after yourself, for example `rahul`:

```bash
git checkout -b your-name
```

### Step 2: Push your changes to your branch

```bash
git add .
git commit -m "short message about what you did"
git push origin your-name
```

### Step 3: Push to the staging branch

After pushing to your branch, merge your work into `staging`.

Option A (recommended): open a **Pull Request** on GitHub from `your-name` into `staging`.

Option B: from the command line:

```bash
git checkout staging
git pull origin staging
git merge your-name
git push origin staging
```

### Step 4: Pull the latest changes from staging

Do this **every day before you start working**:

```bash
git checkout staging
git pull origin staging
```

Then bring those updates into your own branch:

```bash
git checkout your-name
git merge staging
```

If Git reports a merge conflict, fix the files it marks, then run `git add .` and `git commit`. If you are stuck, ask the code reviewer.

---

## 6. Rules for the Team

- Work only in your own branch, then push to `staging`.
- Pull from `staging` before you start working each day.
- Do not commit passwords, AWS keys or any secret keys.
- The code reviewer checks the code before it goes further.
