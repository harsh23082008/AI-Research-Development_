# Local setup, execution, and smoke checks

## Option A: workspace helper (Windows)

The PowerShell launcher is specific to this workspace. It expects a provisioned `local-runtime/mysql/data`, `local-runtime/mysql/app-password.txt`, MySQL 8, JDK, Maven, and Tomcat. Runtime data and credentials are ignored by Git.

```powershell
Set-ExecutionPolicy -Scope Process Bypass
.\start-local.ps1
```

Browse to `http://localhost:8080/research-platform/`. Stop services with `.\stop-local.ps1`. If MySQL/Tomcat are installed elsewhere, provide `-MySqlHome`/`-TomcatHome` to start and `-TomcatHome` to stop. Check `local-runtime/mysql/error.log`, `local-runtime/tomcat.stdout.log`, and `local-runtime/tomcat.stderr.log` when startup fails.

## Option B: provision a fresh local runtime

1. Install JDK 17+, Maven 3.9+, MySQL 8, and Tomcat 10.1+ (this app targets Jakarta Servlet 6; Tomcat 11 is supported).
2. Create a local MySQL database and app account. Either run `database.sql` as an administrative MySQL user or create the database/user first and run the schema in that database. Keep credentials outside source control.
3. Set the DB connection environment in the same PowerShell session that launches Tomcat:

   ```powershell
   $env:DB_URL = 'jdbc:mysql://127.0.0.1:3306/ai_research_platform?useSSL=false&serverTimezone=UTC'
   $env:DB_USER = 'ai_research_app'
   $env:DB_PASSWORD = '<your local secret>'
   $env:UPLOAD_DIRECTORY = Join-Path $PWD 'private-uploads'
   $env:UPLOAD_MAX_BYTES = '52428800'
   ```

4. Build and test: `mvn clean package`.
5. Create an initial administrator. `CreateAdmin` requires an interactive console and the app classes, dependencies, and DB environment. On Windows, from the project root after packaging, one classpath form is:

   ```powershell
   $deps = (Get-ChildItem "$env:USERPROFILE\.m2\repository\*.jar" -Recurse | ForEach-Object FullName) -join ';'
   $classpath = "target\classes;$deps"
   java -cp $classpath com.airesearch.config.CreateAdmin
   ```

   If the classpath command cannot locate MySQL Connector/J or BCrypt, assemble a smaller dependency classpath from the relevant Maven artifacts or use an IDE run configuration with Maven dependencies. The password prompt is not echoed.
6. Copy `target/research-platform.war` into Tomcat's `webapps` directory, start Tomcat, and visit `http://localhost:8080/research-platform/`.

## Configuration reference

| Setting | Required | Description |
| --- | --- | --- |
| `DB_URL` | Yes | JDBC MySQL URL for the application schema. |
| `DB_USER` | Yes | Dedicated application DB login. |
| `DB_PASSWORD` | Yes | Secret for the application DB login. |
| `UPLOAD_DIRECTORY` | Recommended | Private filesystem path outside the public web root. |
| `UPLOAD_MAX_BYTES` | Optional | App upload limit; default follows the 50 MB multipart cap. |

`DB_URL`, `DB_USER`, and `DB_PASSWORD` override an optional ignored `db.properties`. Do not put real credentials in tracked configuration.

## Functional smoke checklist

After login as an administrator:

1. Create an active researcher account.
2. Create a project, assign the researcher, and change the project status.
3. Add, edit, and remove an infrastructure resource.
4. Open usage reports. A newly created resource should show zero usage until `resource_usage` rows are recorded.

After login as that researcher:

1. Create a dataset inside the assigned project, search it, edit metadata, download it, and delete it.
2. Queue a training simulation using a dataset from the same project; observe queued/running/completed progress and linked experiment output. Try queued cancellation while it remains queued.
3. Create an experiment, add a project comment, and confirm the project team is visible.
4. Confirm direct access to an admin URL returns 403 and unauthenticated access redirects to login.

These are manual HTTP/database checks, not automated integration tests. Record actual results before claiming them in a submission.

## Troubleshooting

| Symptom | Check |
| --- | --- |
| `mvn` or `java` not recognized | Install Maven/JDK and reopen PowerShell; verify `mvn -version` and `java -version`. |
| Launcher says MySQL data is not bootstrapped | Follow Option B or restore the ignored local runtime. The database files are not part of the project source. |
| MySQL connection refused | Confirm service is listening at the host/port in `DB_URL`; workspace helper uses port 3307. Inspect MySQL error log. |
| `Database is not configured` | Set `DB_URL`, `DB_USER`, `DB_PASSWORD` in Tomcat's process environment. |
| Tomcat 404 | Confirm WAR deployed as `webapps/research-platform.war`; URL context is `/research-platform/`. |
| JSP/CSS appears stale | Stop Tomcat, remove only its generated `work` cache under its configured `CATALINA_BASE`, start again, then hard-refresh browser. |
| Upload fails | Verify the upload directory exists/is writable and is not under the web root; check size and allowed extension. |
| Schema migration FK name error | Inspect `information_schema.REFERENTIAL_CONSTRAINTS`, substitute the actual old FK name in the migration, and rerun after backup. |
