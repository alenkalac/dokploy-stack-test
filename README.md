# dokploy-stack-test

Minimal hello-world Java app for testing Dokploy's stack (docker-compose) feature.

## Stack

- `app` — Java 17 HTTP server packaged as a fat jar, built from `Dockerfile`
- `db` — MariaDB 11.4 with a `hello` database/user

## Endpoints

| Path      | What it does                                  |
|-----------|-----------------------------------------------|
| `/`       | `Hello World from Java!`                      |
| `/health` | `OK` (container health check)                 |
| `/db`     | Connects to MariaDB and prints its version    |

## Run locally

```bash
docker compose up --build
```

Then open:

- http://localhost:8080/ — hello world
- http://localhost:8080/db — MariaDB connectivity check

Stop with `docker compose down`. Add `-v` to also delete the database volume.

## Deploy as a Dokploy stack

1. Push this repo to Git.
2. In Dokploy create a new **Compose / Stack** and point it at the repo.
3. Dokploy builds `app` from `Dockerfile` and starts the stack from
   `docker-compose.yml`.

If you prefer to build the image yourself and pull it instead, replace the
`build: .` line in `docker-compose.yml` with `image: <registry>/hello-java:latest`.

## Configuration

The app reads these environment variables (already set in `docker-compose.yml`):

- `PORT` — HTTP port (default `8080`)
- `DB_URL` — JDBC URL (default `jdbc:mariadb://localhost:3306/hello`)
- `DB_USER` — DB user (default `hello`)
- `DB_PASSWORD` — DB password (default `hello`)
