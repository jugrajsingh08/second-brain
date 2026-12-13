# Deploying Second Brain

## Current public deployment

| Component | Hosting | Public URL |
| --- | --- | --- |
| React frontend | Vercel | https://second-brain-uday-e0e2.vercel.app |
| Spring Boot backend | Render Docker web service | https://second-brain-87gv.onrender.com |
| Backend health | Render | https://second-brain-87gv.onrender.com/health |
| Relational database | TiDB Cloud Starter | MySQL-compatible |

The production smoke test verified the backend health response, tag creation, note creation with a tag, persistence after a browser refresh, and search by note content.

**The live app is a shared public, read-only demo. Visitors can browse and search notes; the backend rejects create, update, and delete requests. It does not have login or per-user data isolation. Do not store private or sensitive information.**

## 1. Database — TiDB Cloud Starter

The deployed backend uses a MySQL-compatible TiDB Cloud Starter database. Create a database named `second_brain` in the TiDB SQL editor:

```sql
CREATE DATABASE second_brain;
```

Open the instance's **Connect** panel and copy the public host, port, username, and generated password. Keep all credentials private; never commit them to GitHub or put them in frontend environment variables.

TiDB Starter public connections require TLS. The JDBC URL format used by this project is:

```text
jdbc:mysql://<TIDB_HOST>:4000/second_brain?sslMode=VERIFY_IDENTITY
```

The deployed TiDB endpoint is in AWS Tokyo (the hostname contains `ap-northeast-1`), while the Render service is hosted in Singapore. This setup works, though cross-region traffic may add some latency.

TiDB plans, quotas, and billing policies can change. Check the current TiDB dashboard before creating resources. To avoid enabling usage-based charges, keep the monthly spending limit at $0.00; requests may be throttled when the included quota is exhausted.

Official references:
- [TiDB Cloud Starter limits and quotas](https://docs.pingcap.com/tidbcloud/serverless-limitations/)
- [Connect to TiDB with JDBC](https://docs.pingcap.com/developer/dev-guide-sample-application-java-jdbc/)

## 2. Backend — Render

The existing production service is named `second-brain` and is connected to `jugrajsingh08/second-brain`, branch `main`.

| Setting | Value |
| --- | --- |
| Service type | Web Service |
| Runtime | Docker |
| Branch | `main` |
| Root Directory | `second-brain` |
| Dockerfile Path | `Dockerfile` |
| Health Check Path | `/health` |
| Region | Singapore |
| Instance | Free |

The Dockerfile builds the Spring Boot application with Java 17 and runs the packaged JAR. Render injects the `PORT` variable; the application reads it through `server.port=${PORT:8080}`.

Configure these variables in Render → service → Environment:

| Key | Value |
| --- | --- |
| `DB_URL` | `jdbc:mysql://<TIDB_HOST>:4000/second_brain?sslMode=VERIFY_IDENTITY` |
| `DB_USERNAME` | Full generated TiDB username, including its `.root` suffix |
| `DB_PASSWORD` | Generated TiDB password |
| `DB_POOL_SIZE` | `2` |
| `DDL_AUTO` | `update` |
| `CORS_ALLOWED_ORIGINS` | Exact Vercel origin(s), comma-separated |
| `DEMO_READ_ONLY` | `true` |

`DEMO_READ_ONLY` defaults to `true` in the application even if the environment variable is absent. The production API therefore rejects `POST`, `PUT`, `PATCH`, and `DELETE` with HTTP 403. Do not change this to `false` on the public Render service. For local development only, set `DEMO_READ_ONLY=false` to re-enable CRUD.

Do not set `PORT` manually. Do not commit actual database credentials.

Test the backend at:

```text
https://second-brain-87gv.onrender.com/health
```

The JSON response should include `"status":"RUNNING"`.

Render free web services can spin down after inactivity, so the first request may take longer while the service wakes. The database is hosted externally on TiDB; it is not stored on the Render container filesystem. Check [Render's current free-instance limitations](https://render.com/docs/free).

## 3. Frontend — Vercel

The Vercel project is connected to this GitHub repository and deploys the `frontend` directory.

| Setting | Value |
| --- | --- |
| Root Directory | `frontend` |
| Framework Preset | Vite |
| Build Command | `npm run build` |
| Output Directory | `dist` |
| Production URL | https://second-brain-uday-e0e2.vercel.app |

Add this environment variable in Vercel → Project Settings → Environment Variables:

| Key | Value |
| --- | --- |
| `VITE_API_BASE_URL` | `https://second-brain-87gv.onrender.com` |

Use the backend base URL without a trailing slash and without an `/api` suffix. Vite inlines `VITE_*` variables at build time, so redeploy the frontend after changing this value.

## Vercel deployment protection troubleshooting

The production frontend URL currently returns a Vercel Authentication redirect to unauthenticated visitors. This is controlled in Vercel project settings; it is not controlled by `vercel.json`.

To keep preview deployments protected while making the production demo public:

1. Open the Vercel dashboard and select the Second Brain frontend project.
2. Open **Settings → Deployment Protection**.
3. Under **Vercel Authentication**, set the scope to **Preview**, not **All Deployments**.
4. Save the setting and test the production URL in a private/incognito browser window.

This keeps preview deployments protected while allowing the production URL to be viewed without a Vercel login. The API is independently read-only, so anonymous visitors cannot modify the shared sample workspace.

## 4. CORS

The backend reads `CORS_ALLOWED_ORIGINS` from its environment. Set it in Render to the exact Vercel origin used by the browser, for example:

```text
CORS_ALLOWED_ORIGINS=https://second-brain-uday-e0e2.vercel.app
```

If additional Vercel production aliases are used, include each exact origin separated by commas. Use the scheme and hostname only—no path and no trailing slash. Redeploy the backend after changing this variable.

## 5. Production verification

The following production checks have been completed:

1. Open the Vercel frontend and confirm the header reports `RUNNING · v1.0.0`.
2. Create the `Java` tag.
3. Create the `Java Backend Revision` note and associate the Java tag.
4. Refresh the page and confirm the note and tag remain.
5. Search for `dependency injection` and confirm the note appears.
6. Open the Render `/health` endpoint and confirm the JSON health response.

The live demo currently contains this sample note and tag. Edit and delete endpoints are implemented and covered by the backend test suite; they were not part of the browser smoke test above.

## Security and operating limitations

- There is no login, user authentication, or per-user workspace isolation. The production API is read-only: `GET`, `HEAD`, and `OPTIONS` are allowed, while all other HTTP methods are rejected.
- Use only synthetic demo content. Never store credentials, private notes, or personal information.
- Do not expose `DB_PASSWORD` in frontend settings, screenshots, issue reports, or Git history.
- TiDB credentials belong only in Render environment variables.
- Render's free service may spin down after inactivity; a cold start can make the first request slow.
