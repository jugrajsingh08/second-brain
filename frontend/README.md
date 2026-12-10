# Second Brain — Frontend

React + Vite client for the `second-brain` Spring Boot API.

## Features

- Backend health status from `GET /`
- Paginated note list from `GET /notes` with sorting
- Title search via `GET /notes/search?keyword=`
- Create (`POST /notes`), update (`PUT /notes/{id}`) and delete (`DELETE /notes/{id}`) notes
- Tag creation via `POST /tags`

The API only exposes tag creation, so tags created during the session are kept in
memory and offered in the note form. Notes are created with `tagIds`.

## Run

Start the backend at `http://localhost:8080` (requires MySQL), then:

```bash
npm install
npm run dev
```

Vite proxies `/api/*` to the backend, so `/api/notes` becomes
`http://localhost:8080/notes`. Start the backend before the frontend if you want
the health pill to show `RUNNING` on first load.

To point at a different backend URL, set `VITE_API_BASE_URL` (for example
`VITE_API_BASE_URL=http://localhost:8080`).

## Scripts

- `npm run dev` — dev server with HMR
- `npm run build` — production build to `dist/`
- `npm run lint` — Oxlint
- `npm run preview` — preview the production build
