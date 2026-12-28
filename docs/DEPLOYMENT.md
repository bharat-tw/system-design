# Deployment guide

## Current deployment status

- **Vercel frontend:** https://topmate-url-shortener.vercel.app
- **Railway Spring Boot API:** https://url-shortener-api-production-064a61f5.up.railway.app
- **Railway project:** `topmate-url-shortener` (managed PostgreSQL, Redis and API services)
- **Deploy mechanism:** authenticated CLI upload from this local workspace. Provider-side GitHub auto-deploy is not connected yet.
- **Health check:** `GET /actuator/health` returned HTTP 200 / `UP` during deployment verification.

## 1. Railway backend deployment

The Railway project is configured with PostgreSQL and Redis services. The API was built from `backend/Dockerfile`, with Railway service variables referencing the managed service variables. `PUBLIC_BASE_URL` and `CORS_ALLOWED_ORIGINS` are set for the public URLs above.

To deploy source updates from this workspace without GitHub:

```sh
npx @railway/cli login
npx @railway/cli up ./backend --path-as-root --service url-shortener-api
```

The API health endpoint is `https://url-shortener-api-production-064a61f5.up.railway.app/actuator/health`; Swagger UI is at `/swagger-ui.html`. Managed resources can incur charges according to the Railway workspace plan; monitor usage in the Railway dashboard.

## 2. Vercel frontend deployment

The Vercel project is `erbharatp/topmate-url-shortener`, deployed from the local `frontend/` directory. `VITE_API_BASE_URL` is saved as a public config variable for Production, Preview and Development.

To deploy source updates without GitHub:

```sh
npx vercel login
npx vercel deploy frontend --prod --project topmate-url-shortener
```

`frontend/vercel.json` handles SPA routes and sets browser security headers. `VITE_API_BASE_URL` is public and embedded in the bundle; never put database credentials, tokens or private API keys in `VITE_*` variables.

`VITE_API_BASE_URL` is public and is embedded in the bundle. Do not set database credentials, tokens or private API keys as `VITE_*` variables.

## 4. Verify the complete public user journey

Use the public Vercel URL and confirm all of these:

- Dashboard shows the backend history query loads successfully (not the network error state).
- Create a long URL; the browser Network panel shows a real `POST /api/urls` and HTTP 201 response.
- Returned short URL uses the deployed API origin; Copy works.
- Open the short URL; verify HTTP 302 and final destination.
- Analytics and recent links show the new link and click count increments to 1 (and increments on another redirect).
- Swagger, `/actuator/health`, CORS and mobile layout load.
- Refresh the Vercel route (e.g. `/architecture`) and verify SPA routing.
- Inspect the built frontend source/Network tab to confirm no credentials are exposed.

CLI smoke tests against the deployed services confirmed: Vercel returns HTTP 200; Railway health returns `UP`; Swagger redirects to its UI; CORS preflight allows the Vercel origin; creating a URL returns 201; resolving its code returns 302; analytics increments to 1; and recent-link history contains the created code. The redirect route was corrected after the first smoke test. Repeat these checks after future deployments. Browser automation and human visual review remain outstanding.

## Automatic deployments from GitHub (without GitHub Actions)

Connect the existing provider projects directly to `bharat-tw/system-design`; this keeps deployments in Vercel and Railway and does not use GitHub Actions for deployment.

### Vercel frontend

In the Vercel dashboard, open `topmate-url-shortener` → **Settings → Git → Connect Git Repository** and select `bharat-tw/system-design`. Set the production branch to `main` and the Root Directory to `frontend`. Keep the existing `VITE_API_BASE_URL` Production environment variable set to the Railway API URL. Vercel will build and deploy pushes to `main`.

### Railway API

In Railway, open the `topmate-url-shortener` project and its `url-shortener-api` service. Under the service's **Settings / Source** configuration, connect `bharat-tw/system-design`, select `main`, and set the Root Directory to `/backend` so Railway uses `backend/Dockerfile`. Preserve the existing production service variables for PostgreSQL, Redis, `PUBLIC_BASE_URL`, and `CORS_ALLOWED_ORIGINS`.

After connecting both providers, push to `main` to deploy. Confirm the Vercel site loads and `GET /actuator/health` returns `UP`. Keep the Vercel origin and Railway `CORS_ALLOWED_ORIGINS` in sync. The CLI commands above remain available for manual deployments.

