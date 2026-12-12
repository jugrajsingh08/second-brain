# Deploying Second Brain

Frontend: **Vercel** (static Vite build) · Backend: **Render** (Docker web service) · Database: **MySQL-compatible TiDB Cloud Starter**

This guide keeps the demo on free tiers. Plan availability and quotas can change, so check the provider's current dashboard before creating resources.

## 1. Create the database (TiDB Cloud Starter)

TiDB Cloud Starter offers a MySQL-compatible connection and a free usage quota for eligible Starter instances. The current quota for each of the first five eligible instances in an organization is 5 GiB row storage, 5 GiB columnar storage, and 50 million Request Units per month. Once the free quota is reached, new connections can be restricted until the quota resets or the instance's spending limit is changed. **Leave the monthly spending limit unset** to avoid enabling usage-based charges.

Official references:
- [TiDB Cloud Starter limits and quotas](https://docs.pingcap.com/tidbcloud/serverless-limitations/)
- [Connect to TiDB with JDBC](https://docs.pingcap.com/developer/dev-guide-sample-application-java-jdbc/)

Steps:

1. Create a TiDB Cloud Starter instance and choose **MySQL-compatible** mode.
2. Choose a region close to the Render service (Singapore, when available).
3. Open the instance's SQL editor and create the application database:

   ```sql
   CREATE DATABASE second_brain;
   ```

4. Open **Connect** and copy the host, port, username, and generated password. TiDB Cloud Starter requires TLS.
5. Keep the host and credentials private. Do not commit them to GitHub or put them in frontend environment variables.

Use a JDBC URL in this format (replace the host with the value shown by TiDB):

```text
jdbc:mysql://<TIDB_HOST>:4000/second_brain?sslMode=VERIFY_IDENTITY
```

## 2. Deploy the backend on Render

Create a **Web Service** from the `jugrajsingh08/second-brain` GitHub repository.

| Setting | Value |
| --- | --- |
| Runtime | **Docker** |
| Branch | `main` |
| Root Directory | `second-brain` |
| Dockerfile Path | `Dockerfile` |
| Health Check Path | `/health` |
| Region | Singapore (or the closest available region) |
| Instance Type | Free |

The Dockerfile builds the Spring Boot application with Java 17 and runs the packaged JAR.

Set these environment variables in Render:

| Key | Value |
| --- | --- |
| `DB_URL` | `jdbc:mysql://<TIDB_HOST>:4000/second_brain?sslMode=VERIFY_IDENTITY` |
| `DB_USERNAME` | Username from the TiDB Connect dialog |
| `DB_PASSWORD` | Generated TiDB password |
| `DB_POOL_SIZE` | `2` |
| `DDL_AUTO` | `update` |
| `CORS_ALLOWED_ORIGINS` | Add the exact Vercel frontend origin after it is deployed |

Do not set `PORT`; Render injects it and the Spring Boot application reads it automatically.

Render Free web services spin down after 15 minutes without inbound traffic and can take about a minute to wake. Their local filesystem is ephemeral, so the database must remain on the external TiDB service. See [Render's free instance limitations](https://render.com/docs/free).

After deployment, test:

```text
https://<your-render-service>.onrender.com/health
```

The response should contain `"status":"RUNNING"`.

## 3. Deploy the frontend on Vercel

Import the same GitHub repository in Vercel and configure:

| Setting | Value |
| --- | --- |
| Root Directory | `frontend` |
| Framework Preset | Vite |
| Build Command | `npm run build` |
| Output Directory | `dist` |

Add this environment variable:

| Key | Value |
| --- | --- |
| `VITE_API_BASE_URL` | `https://<your-render-service>.onrender.com` |

The value is the backend base URL with no trailing slash and no `/api` suffix. It is baked into the frontend at build time, so redeploy the frontend after changing it.

## 4. Allow the deployed frontend in CORS

After Vercel gives you the deployed domain, return to Render and set:

```text
CORS_ALLOWED_ORIGINS=https://<your-vercel-project>.vercel.app
```

Use the exact origin (scheme and hostname only; no trailing slash or path), then redeploy the backend.

## 5. Verify the deployed application

1. Open the Vercel URL.
2. Confirm the header reports the backend as `RUNNING`.
3. Create a test tag and a test note.
4. Refresh the page and confirm the note and tag are still present.
5. Edit the note, search for it, and delete it.
6. Open the Render `/health` endpoint directly.

## Important security limitation

Second Brain currently has no login or user authorization. Its public API allows anyone who can reach the service to create, read, update, and delete the shared notes. Treat it as a public portfolio demo only; do not store private or sensitive information. Add authentication before using it for personal notes or real users.
