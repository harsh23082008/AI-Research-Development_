# Application architecture

## Request path

```mermaid
flowchart LR
  Browser --> JSP[JSP view]
  Browser --> Filter[AuthFilter: session, role, CSRF]
  Filter --> Servlet[Servlet controller]
  Servlet --> Service[Service / workflow]
  Service --> DAO[DAO: SQL and transactions]
  DAO --> DB[(MySQL)]
  Servlet --> JSP
  Servlet --> Files[Private upload directory]
  Service --> Queue[Bounded training executor]
  Queue --> DAO
```

## Package responsibilities

| Package | Responsibility | Examples |
| --- | --- | --- |
| `config` | Infrastructure configuration and one-time bootstrap | `Database`, `CreateAdmin` |
| `filter` | Cross-cutting route authentication, role authorization, CSRF checks | `AuthFilter` |
| `controller` | Parse/validate HTTP input, invoke persistence/workflow components, choose view or redirect | `DatasetServlet`, `ResourceServlet` |
| `service` | Authentication and multi-step application workflows | `AuthService` |
| `dao` | Prepared SQL, row mapping, transactions and access-scoped queries | `ProjectDao`, `DatasetDao`, `ResourceDao`, `ExperimentDao`, `UsageDao`, `TrainingDao` |
| `model` | JavaBean domain/session types | `User` |
| `training` | Bounded asynchronous simulation and lifecycle orchestration | `TrainingEngine` |
| `util` | Shared input and password utilities | `Web`, `Passwords` |
| `WEB-INF/views` | JSP templates unavailable as directly-addressable public pages | `admin`, `researcher`, `auth`, `common` |

The `Database` class is the only JDBC connection factory. SQL belongs in DAO classes; newly extracted resource, usage, and experiment persistence follows this boundary. Older profile and collaboration endpoints still have SQL in their servlet implementation and should be migrated in a future cleanup; avoid adding more controller SQL.

## Dependency rules

1. JSPs render request attributes and submit forms; they do not query the database.
2. Servlets depend on DAO/service classes, not `DriverManager` or SQL.
3. DAOs obtain short-lived connections from `Database`, use prepared statements, and scope reads/writes to the actor's project membership where applicable.
4. Services own workflows spanning multiple DAO operations or background work. Database transactions must commit all related records or roll back together.
5. Models and view attributes should be stable and named; if a DAO's map keys change, update every view and controller that consumes them.
6. File bytes are outside the database; relational metadata stores a generated storage name and the owning dataset/project.

## Authentication and request lifecycle

Login verifies BCrypt hashes and account status, then renews the session. The filter protects `/admin/*` and `/researcher/*`, enforces role boundaries, and checks CSRF tokens on POST. Dataset reads also verify membership in the DAO query; UI visibility alone is not authorization.

## Training lifecycle

`TrainingServlet` validates a request and delegates to `TrainingDao`/`TrainingEngine`. Jobs move through `QUEUED → RUNNING → COMPLETED|FAILED`; a queued job can become `CANCELLED`. The executor is bounded to avoid unbounded thread creation. Completion stores synthetic metrics and linked experiment/log records in a transaction. No real model or GPU work is performed.

## Build layout

- `src/main/java`: Java source
- `src/main/webapp`: public assets, welcome JSP, and protected JSP views
- `src/test/java`: JUnit unit tests
- `database.sql`: fresh-install schema
- `database/migrations`: forward-only upgrades for databases already installed
- `target/research-platform.war`: Maven output (ignored by Git)
- `local-runtime`: local DB, Tomcat base, uploads and logs (ignored by Git)
