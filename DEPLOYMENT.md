# Deploying Second Brain

Frontend: **Vercel** (static Vite build) · Backend: **Render** (Docker web service) · Database: **MySQL**

The backend reads every environment-specific value from environment variables, so the same build
runs locally and in production.

## 1. Database

The backend needs a MySQL database reachable from Render.

**Option A — MySQL on Render (private service + disk).** Create a Render *Private Service* from the
`mysql` Docker image (`mysql:8.4`) with a persistent disk mounted at `/var/lib/mysql`, and these
environment variables:

| Key | Value |
| --- | --- |
| `MYSQL_DATABASE` | `second_brain` |
| `MYSQL_USER` | `second_brain` |
| `MYSQL_PASSWORD` | a strong password |
| `MYSQL_ROOT_PASSWORD` | a strong password |

It is only reachable from other Render services, at an internal address such as
`second-brain-mysql:3306`. MySQL on Render is a paid private service.

**Option B — managed MySQL elsewhere** (Aiven, Railway, PlanetScale-compatible providers, etc.).
Copy the public connection details and add `?sslMode=REQUIRED` to the JDBC URL.

## 2. Backend on Render

Create a **Web Service** from this repository.

| Setting | Value |
| --- | --- |
| Language / Runtime | **Docker** |
| Root Directory | `second-brain` |
| Dockerfile Path | `Dockerfile` |
| Health Check Path | `/health` |

Environment variables:

| Key | Example / notes |
| --- | --- |
| `DB_URL` | `jdbc:mysql://second-brain-mysql:3306/second_brain` (internal, Option A) or the provider's host with `?sslMode=REQUIRED` |
| `DB_USERNAME` | `second_brain` |
| `DB_PASSWORD` | the password from step 1 |
| `CORS_ALLOWED_ORIGINS` | `https://your-app.vercel.app` (comma-separate several) |
| `DDL_AUTO` | optional, defaults to `update`; set `validate` after the schema is settled |
| `DB_POOL_SIZE` | optional, defaults to `5` |

Do **not** set `PORT`: Render injects it, and the app binds to it automatically.

Verify after the first deploy:

```bash
curl https://your-service.onrender.com/health
# {"message":"Welcome to Second Brain", ... "status":"RUNNING" ...}
```

## 3. Frontend on Vercel

Import the repository in Vercel and set:

| Setting | Value |
| --- | --- |
| Root Directory | `frontend` |
| Framework Preset | Vite |
| Build Command | `npm run build` |
| Output Directory | `dist` |
| Environment Variable | `VITE_API_BASE_URL=https://your-service.onrender.com` |

The value is the backend base URL with **no trailing slash and no `/api` suffix**. It is baked in at
build time, so change it and redeploy if the backend URL changes. The Vite dev proxy is only used
when the variable is unset.

After Vercel gives you a domain, put it in the backend's `CORS_ALLOWED_ORIGINS` and redeploy the
backend, otherwise the browser blocks the API calls.

## Local development

```bash
# backend
cd second-brain
DB_PASSWORD=yourpassword ./mvnw spring-boot:run

# frontend (leave VITE_API_BASE_URL unset to use the /api proxy)
cd frontend
npm install
npm run dev
```

Backend tests use an in-memory H2 database, so `./mvnw test` needs no MySQL:

```bash
cd second-brain && ./mvnw test
```

## Notes and limitations

- Render free web services spin down after ~15 minutes idle; the first request afterwards can take
  ~30-60 seconds while the container starts.
- `DDL_AUTO=update` lets Hibernate create/alter tables. It is convenient while the schema evolves but
  is not a migration tool — switch to `validate` plus real migrations when the schema is stable.
- There is no authentication yet. Anyone with the URL can read and write notes.
