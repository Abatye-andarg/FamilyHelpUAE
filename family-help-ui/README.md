# FamilyHelpUAE: web UI

The React 19 + Vite front-end for [FamilyHelpUAE](../README.md).

```bash
npm install
VITE_API_BASE_URL=http://localhost:8080/api npm run dev
```

| Variable | Purpose | Default |
|---|---|---|
| `VITE_API_BASE_URL` | API base URL, including `/api` | `https://localhost:8443/api` |

On Vercel, set the project's root directory to `family-help-ui` and add `VITE_API_BASE_URL`. `vercel.json` sends every route to `index.html`, so refreshing a page such as `/dashboard` works.
