# specifications

Shared BDD specifications for the Insurance Policy system. Single source of truth consumed by both backend and frontend test runners.

## Tag Conventions

| Tag | Domain | Application | Exposition | E2E | Frontend | Purpose |
|-----|--------|-------------|------------|-----|----------|---------|
| *(no tag)* | RUN | RUN | RUN | RUN | RUN | Shared business behavior |
| `@frontend-only` | skip | skip | skip | skip | RUN | UI-specific (form validation) |
| `@backend-only` | RUN | RUN | RUN | RUN | skip | Backend-only (null dates, invalid status) |
| `@exposition-only` | skip | skip | RUN | skip | skip | HTTP-layer only (403 forbidden) |
| `@wip` | skip | skip | skip | skip | skip | Work in progress |

## Structure

```
features/
  insurance-policy/
    insurance-policy.feature
```

## Usage

### Backend (Maven/Cucumber)

`maven-resources-plugin` copies feature files from `specifications/` to `build/classes/features/` at build time. No symlinks needed.

### Frontend (Cucumber.js/Playwright)

Referenced directly via relative path in `cucumber.mjs`:
```js
paths: ["../specifications/features/**/*.feature"]
```
