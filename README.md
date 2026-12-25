# Profile Docker App

A Notes REST API (Spring Boot) that is **dockerized with profile selection via an environment variable**:

| | `dev` profile | `prod` profile |
|---|---|---|
| Database | H2 in memory | MySQL 8 (separate container) |
| Sample data | seeded on start | never seeded |
| SQL logging / H2 console | on | off |
| Schema | `create-drop` | `update` |
| Label shown in the UI / `/api/info` | `DEVELOPMENT` | `PRODUCTION` |
| Docker port | 8080 | 8081 |

## Task steps implemented
1. **`SPRING_PROFILES_ACTIVE` in `docker-compose.yml`** - set for `app-dev` and `app-prod`
2. **Separate images for dev and prod** - one `Dockerfile` with `ARG APP_PROFILE`, built as
   `profile-docker-app:dev` and `profile-docker-app:prod`
3. **Verify the correct DB per profile** - `GET /api/info` reads the live JDBC connection; startup log line; `scripts/verify.sh`; automated tests
4. **Document how to switch profiles locally** - see below

> Two different "profiles": **Compose profiles** (`--profile dev|prod`) choose which *containers* start.
> **Spring profiles** (`SPRING_PROFILES_ACTIVE`) choose which *configuration* the app uses inside the container.

---

## 1) Run with Docker

### Dev (H2)
```bash
docker compose --profile dev up --build -d
```
Open http://localhost:8080

### Prod (MySQL)
```bash
cp .env.example .env            # Windows: copy .env.example .env  (optional, defaults exist)
docker compose --profile prod up --build -d
```
Open http://localhost:8081

Both at once: `docker compose --profile dev --profile prod up --build -d`

### Build the images yourself (Step 2)
```bash
docker build --build-arg APP_PROFILE=dev  -t profile-docker-app:dev  .
docker build --build-arg APP_PROFILE=prod -t profile-docker-app:prod .
```
The two images differ only in the **default** profile baked in with `ENV SPRING_PROFILES_ACTIVE`.
The environment variable always wins at run time, so one image is enough if you prefer:
```bash
docker run --rm -p 8080:8080 -e SPRING_PROFILES_ACTIVE=dev profile-docker-app:dev
```
(`prod` additionally needs the `DB_*` variables and a reachable MySQL.)

---

## 2) Verify the correct database is used (Step 3)

**a) Ask the app** (reads the live connection, not the config file):
```bash
curl http://localhost:8080/api/info     # dev
curl http://localhost:8081/api/info     # prod
```
Expected:
```json
// dev
{"environmentLabel":"DEVELOPMENT","activeProfiles":["dev"],"database":"H2","databaseVersion":"2.x","jdbcUrl":"jdbc:h2:mem:notes_dev"}
// prod
{"environmentLabel":"PRODUCTION","activeProfiles":["prod"],"database":"MySQL","databaseVersion":"8.0.x","jdbcUrl":"jdbc:mysql://mysql:3306/notesdb?..."}
```
Or run `./scripts/verify.sh`. The web page at `/` shows the same information in a coloured banner (blue = dev, red = prod).

**b) Check the startup log**
```bash
docker compose logs app-dev  | grep "ACTIVE PROFILE"
docker compose logs app-prod | grep "ACTIVE PROFILE"
```
**c) Look at the data**
- dev: three sample notes exist; http://localhost:8080/h2-console works (JDBC URL `jdbc:h2:mem:notes_dev`, user `sa`, empty password); http://localhost:8081/h2-console returns 404.
- prod: starts empty; data is stored in MySQL and survives restarts:
  ```bash
  docker exec -it profile-mysql mysql -unotes_user -p notesdb -e "SELECT * FROM notes;"
  ```
  (password from `.env`, default `notes_pass`)

**d) Automated tests** (no MySQL needed):
```bash
mvn test
```
`DevProfileTest` starts the app with `dev` and asserts H2. `ProdProfileConfigTest` loads the `prod` configuration and asserts MySQL, no H2 console and no SQL logging.

---

## 3) Switch profiles locally, without Docker (Step 4)

The profile is chosen with `SPRING_PROFILES_ACTIVE` (or `--spring.profiles.active`). With no profile, the app runs with the *default* profile on an embedded H2 database and the label says "DEFAULT".

| How | dev | prod |
|-----|-----|------|
| Maven flag | `mvn spring-boot:run -Dspring-boot.run.profiles=dev` | `mvn spring-boot:run -Dspring-boot.run.profiles=prod` |
| Env var, Linux/macOS | `SPRING_PROFILES_ACTIVE=dev mvn spring-boot:run` | `SPRING_PROFILES_ACTIVE=prod DB_PASSWORD=notes_pass mvn spring-boot:run` |
| Env var, PowerShell | `$env:SPRING_PROFILES_ACTIVE="dev"; mvn spring-boot:run` | `$env:SPRING_PROFILES_ACTIVE="prod"; $env:DB_PASSWORD="notes_pass"; mvn spring-boot:run` |
| Env var, cmd.exe | `set SPRING_PROFILES_ACTIVE=dev && mvn spring-boot:run` | `set SPRING_PROFILES_ACTIVE=prod && set DB_PASSWORD=notes_pass && mvn spring-boot:run` |
| Packaged jar | `java -jar target/profile-docker-app-1.0.0.jar --spring.profiles.active=dev` | `java -jar target/profile-docker-app-1.0.0.jar --spring.profiles.active=prod` |
| IntelliJ | Run Configuration -> *Active profiles* = `dev` | *Active profiles* = `prod` + Environment variables `DB_PASSWORD=...` |

**Running `prod` locally needs a MySQL server.** Easiest: start only the MySQL container, then point the app at the host port 3309:
```bash
docker compose --profile prod up -d mysql
SPRING_PROFILES_ACTIVE=prod DB_HOST=localhost DB_PORT=3309 DB_USER=notes_user DB_PASSWORD=notes_pass mvn spring-boot:run
```
(`DB_PASSWORD` has no default in the prod profile on purpose; the app refuses to start without it.)

Precedence (highest first): command-line argument -> JVM `-D` property -> environment variable -> `application.properties`.

---

## 4) Stop and clean up
```bash
docker compose --profile dev --profile prod stop      # stop containers
docker compose --profile dev --profile prod down      # remove containers, keep MySQL data
docker compose --profile dev --profile prod down -v   # remove containers AND the MySQL data volume
docker rmi profile-docker-app:dev profile-docker-app:prod   # remove the images
```

## Troubleshooting
- **`app-prod` exits at startup:** run `docker compose logs app-prod`. A missing `DB_PASSWORD` or a wrong MySQL password are the usual causes. After changing DB passwords run `docker compose --profile prod down -v` first (the old volume keeps the old password).
- **Port in use:** change the left side of `8080:8080`, `8081:8080` or `3309:3306` in `docker-compose.yml`.
- **Nothing starts with `docker compose up`:** every service has a Compose profile, so you must pass `--profile dev` or `--profile prod`.
