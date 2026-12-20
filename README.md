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

## 3. Database Connection (disabled initially)

The database connection is **disabled by default** in `application.properties`, so the app can start before the database is set up.

When you are ready to connect:

1. Start the database with `docker compose up -d`
2. Open `src/main/resources/application.properties`
3. **Uncomment** the database lines:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/kyc_db
spring.datasource.username=kyc_user
spring.datasource.password=kyc_pass123
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
```

4. Run the Spring Boot application

---

## 4. Git Workflow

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

## 5. Rules for the Team

- Work only in your own branch, then push to `staging`.
- Pull from `staging` before you start working each day.
- Do not commit passwords, AWS keys or any secret keys.
- The code reviewer checks the code before it goes further.
