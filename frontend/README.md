# Second Brain — Frontend

React + Vite client for the Second Brain Spring Boot API.

## Features

- Backend health status from `GET /`
- Paginated note list from `GET /notes` with sorting
- Case-insensitive title and content search via `GET /notes/search?keyword=`
- Create (`POST /notes`), update (`PUT /notes/{id}`), and delete (`DELETE /notes/{id}`) notes
- Load existing tags via `GET /tags`
- Create tags via `POST /tags`
- Associate tags with notes using tag IDs

## Run locally

Start the Spring Boot backend at `http://localhost:8080` first. The backend requires a reachable MySQL database.

Then, from the `frontend` directory:

```bash
npm ci
npm run dev
```

Vite proxies `/api/*` to the backend and removes the `/api` prefix. For example, `/api/notes` is forwarded to `http://localhost:8080/notes`.

## Production configuration

Set `VITE_API_BASE_URL` to the absolute backend URL, with no trailing slash and no `/api` suffix. For example:

```env
VITE_API_BASE_URL=https://your-backend.onrender.com
```

Vite inlines `VITE_*` variables at build time, so redeploy the frontend after changing this value. The backend must allow the exact frontend origin through `CORS_ALLOWED_ORIGINS`.

See [../DEPLOYMENT.md](../DEPLOYMENT.md) for the full Vercel and Render walkthrough.

## Scripts

- `npm run dev` — start the Vite development server
- `npm run build` — create the production build in `dist/`
- `npm run lint` — run Oxlint
- `npm run preview` — preview the production build locally
