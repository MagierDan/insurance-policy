# Insurance Policy Frontend

React frontend for insurance policy management.

## Tech Stack

- React 19, TypeScript, Vite
- React Router for navigation
- Cucumber.js for BDD tests

## Getting Started

```bash
npm install
npm run dev
```

The app runs on http://localhost:5173 by default and expects the backend API at http://localhost:8080.

## Scripts

| Command | Description |
|---------|-------------|
| `npm run dev` | Start dev server |
| `npm run build` | Type-check and build for production |
| `npm run lint` | Run ESLint |
| `npm run test:bdd` | Run Cucumber BDD tests (starts Vite on port 5199) |

## BDD Tests

Feature specifications are shared with the backend via `police-assurance-specifications/`.
Frontend-specific scenarios are tagged `@frontend-only`.

```bash
npm run test:bdd
```
