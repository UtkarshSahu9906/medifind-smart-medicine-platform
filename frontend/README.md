# MediFind frontend

Use Node 22.12+ and run these commands inside frontend:

```sh
npm ci
npm run dev
```

Open http://localhost:5173. The sample order works without Spring Boot or an account.

1. Choose quantity and select 12. Lakeview fills 10 units and Green Cross fills 2. Compare the request with the sample response.
2. Create the sample order. Confirm it, start processing and mark it ready for pickup.
3. Assign the nearest available agent for the Lakeview pickup. Start over to reset the example.
4. Switch to Live search to query the connected server. An empty list means the search succeeded with no matches.

The sample tab runs in memory and writes nothing to the server. The live tab, medicines page and account dashboards use the configured API. The Vite development server forwards /api to http://localhost:8080 by default. For the public search demo run:

```sh
API_TARGET=https://34-100-140-188.sslip.io npm run dev
```

The public demo only exposes medicine search. Use a local backend for account and dashboard workflows. For a production build, serve /api on the same origin or set VITE_API_URL to a CORS-enabled API base including /api. Configure SPA fallback to index.html for frontend routes.

Run npm run lint and npm run build before deployment.

The [public portfolio demo](https://34-100-140-188.sslip.io/) uses `VITE_PUBLIC_DEMO=true npm run build`. This replaces guest account links with Swagger UI and GitHub. Serve the build at / alongside the existing search and Swagger routes.
