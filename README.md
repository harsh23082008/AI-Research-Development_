# ResearchOS — AI Research & Development Platform

ResearchOS is a Java web application for managing research projects, project teams, datasets, simulated model training, experiment records, infrastructure resources, and recorded resource usage. It is built with Jakarta Servlets/JSP, JDBC, MySQL, and Maven.

## What is implemented

- Role based `ADMIN` and `RESEARCHER` sign in, BCrypt password storage, session renewal, CSRF checks for authenticated form posts, and role protected routes.
- Project creation, status management, membership administration, researcher project views, and team comments.
- Private dataset upload, download, metadata editing, search, and deletion, with project membership checks.
- Queued training simulations with bounded asynchronous execution, cancellation while queued, progress, completion/failure state, synthetic metrics, and linked experiment/log records. Results do not come from a real ML framework.
- Experiment record creation and listing; resource create/edit/delete; and a 30 day report aggregated from persisted `resource_usage` rows.

Feature boundaries and remaining work are tracked in [DEVELOPMENT_PLAN.md](DEVELOPMENT_PLAN.md). The database tables and key relationships are described in [docs/DATA_MODEL.md](docs/DATA_MODEL.md), and module responsibilities in [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md).

## Fastest local run (this workspace on Windows)

The checked-in helper expects the local installations below and uses an ignored `local-runtime/` directory for isolated MySQL/Tomcat data. It builds the WAR if source is newer, starts services in the background, deploys the WAR, and opens the app.

1. Install JDK 17 or newer and Maven, then ensure `java` and `mvn` work in PowerShell. This workspace's helper currently uses `C:\Program Files\Java\jdk-26.0.2`.
2. Install MySQL 8 at `C:\Program Files\MySQL\MySQL Server 8.0` and Tomcat 11 at `C:\Program Files\Apache Software Foundation\Tomcat 11.0` (or pass alternate locations to the script).
3. From the project root, run:

   ```powershell
   Set-ExecutionPolicy -Scope Process Bypass
   .\start-local.ps1
   ```

4. Open [http://localhost:8080/research-platform/](http://localhost:8080/research-platform/). If the browser opened before deployment finished, refresh after a few seconds.
5. Stop the workspace services with:

   ```powershell
   .\stop-local.ps1
   ```

If `local-runtime/mysql/app-password.txt` or the initialized local data directory is absent, this start script will stop with a message; follow [docs/LOCAL_SETUP.md](docs/LOCAL_SETUP.md) for a clean local bootstrap. Optional script parameters are `-MySqlHome` and `-TomcatHome`.

## Manual setup (any supported environment)

Prerequisites: JDK 17+, Maven 3.9+, MySQL 8, and Tomcat 10.1+ (Tomcat 11 is used in this workspace).

1. Create the database by running `mysql -u root -p < database.sql`. For an existing V1 install, read the migration instructions in `database/migrations/` and [docs/DATA_MODEL.md](docs/DATA_MODEL.md).
2. Create a dedicated MySQL user and grant it only the privileges required by the application. Configure `DB_URL`, `DB_USER`, and `DB_PASSWORD`; never commit production credentials. `Database` reads these environment variables first, then `src/main/resources/db.properties` if present.
3. Set `UPLOAD_DIRECTORY` to a directory outside the public web root. `UPLOAD_MAX_BYTES` defaults to the servlet's 50 MB upload cap; setting it lower tightens accepted file sizes.
4. Create an administrator after setting the DB variables. Build the WAR (`mvn clean package`), then run `com.airesearch.config.CreateAdmin` in an interactive terminal with the built application's classes and dependency jars on the classpath. The helper prompts for the name/email/password and stores only a BCrypt hash. No default account is seeded.
5. Deploy `target/research-platform.war` to Tomcat and start Tomcat. Browse to `/research-platform/`.
6. For HTTPS deployment, terminate TLS at a trusted proxy/container and enable the secure session-cookie setting in `src/main/webapp/WEB-INF/web.xml`.

Detailed examples, smoke checks, and troubleshooting are in [docs/LOCAL_SETUP.md](docs/LOCAL_SETUP.md).

## Build and verification

```powershell
mvn clean package
```

This compiles the Java sources, runs the JUnit unit tests, and creates `target/research-platform.war`. Run `mvn test` for only the test suite. Local HTTP/database checks require MySQL and Tomcat to be running and are described in `docs/LOCAL_SETUP.md`.

## Security and scope notes

- Uploaded files use random stored names and must be held outside the public web directory. Do not point uploads to `src/main/webapp`.
- Use a least privilege DB user and a secret manager or protected environment variables outside local development.
- Synthetic training is explicitly identified as a simulation; resource usage is not generated automatically by the simulator.
- Add screenshots and team contribution names before submission; those are project-specific and are not fabricated here.


## Demo Login Credentials

Use the following credentials to log in to the locally running ResearchOS application.

**Login URL:** http://localhost:8081/research-platform/

| Field | Value |
|---|---|
| Email / ID | admin@researchos.local |
| Password | Admin@1234 |
| Role | ADMIN |

**Note:** These credentials are intended for local demonstration and testing only. Do not use them in production.
