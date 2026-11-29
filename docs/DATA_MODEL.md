# Data model and integrity

The schema uses MySQL 8 InnoDB, `utf8mb4`, foreign keys, domain enums, indexes, and checks. Projects are the primary collaboration boundary. Membership is a many-to-many relation, and dataset/training/experiment records retain explicit project and actor references for auditability and access control.

```mermaid
erDiagram
  USERS ||--o{ PROJECTS : owns
  USERS ||--o{ PROJECT_MEMBERS : joins
  PROJECTS ||--o{ PROJECT_MEMBERS : includes
  PROJECTS ||--o{ DATASETS : stores
  USERS ||--o{ DATASETS : uploads
  PROJECTS ||--o{ TRAINING_JOBS : runs
  DATASETS ||--o{ TRAINING_JOBS : trains_on
  USERS ||--o{ TRAINING_JOBS : creates
  TRAINING_JOBS ||--o| EXPERIMENTS : produces
  PROJECTS ||--o{ EXPERIMENTS : tracks
  EXPERIMENTS ||--o{ EXPERIMENT_LOGS : records
  RESOURCES ||--o{ RESOURCE_USAGE : measures
  PROJECTS ||--o{ PROJECT_COMMENTS : discusses
  USERS ||--o{ PROJECT_COMMENTS : authors
  USERS ||--o{ NOTIFICATIONS : receives
  USERS ||--o{ ACTIVITY_LOGS : acts
```

## Table guide

| Table | Purpose and important structure |
| --- | --- |
| `users` | Accounts; unique email, role, active state, BCrypt hash, timestamps. |
| `projects` | Project ownership, lifecycle status, dates. Owner deletion is restricted. |
| `project_members` | Team membership and team role; composite primary key `(project_id,user_id)` prevents duplicate membership. |
| `datasets` | Project metadata and generated stored filename; original filename is display-only. File size is nonnegative. |
| `training_jobs` | Hyperparameters, lifecycle timestamps, progress, result JSON and failure text. Jobs are constrained to use a dataset in the same project (V2). |
| `experiments` | Research record with JSON parameters and optional metrics, dataset, or originating job. |
| `experiment_logs` | Append-only messages associated with an experiment. |
| `resources` | Capacity and available capacity; a check prevents negative values or available capacity exceeding total. |
| `resource_usage` | Timestamped usage facts; reports aggregate actual stored entries, not estimated simulator consumption. |
| `project_comments` | Timestamped project updates with author references. |
| `notifications` | User-scoped notifications with nullable read timestamp. |
| `activity_logs` | Actor/action/entity audit events with optional JSON details. |
| `schema_migrations` | Applied migration identifier and description for upgrade tracking. |

## Integrity and indexes

- Unique email and stored upload name prevent identity/file collisions.
- Foreign keys encode ownership and lifecycle: project members/comments cascade with a project; referenced users/resources use restrictive or `SET NULL` behavior where preserving history matters.
- The `(project_id,id)` unique key on `datasets` supports a composite FK from `training_jobs(project_id,dataset_id)`. This prevents a valid dataset ID from being paired with a different project ID.
- Indexes cover membership lookup by user, project status/owner, project dataset lookup, job status/time, experiment project/time, usage time/project, and user notification state.
- `CHECK` constraints bound file size, capacities, epochs, and job progress.

## Migration procedure

`database.sql` is the fresh-install schema and includes the current V2 structure. For a previously created V1 database, back up first, run the diagnostic query at the top of `database/migrations/V2__training_dataset_project_integrity.sql`, resolve any cross-project training rows, then apply the DDL. If the old dataset FK is named differently, inspect `information_schema.REFERENTIAL_CONSTRAINTS` and substitute its actual name in the migration's `DROP FOREIGN KEY` clause. Confirm the V2 row exists in `schema_migrations` and verify the FK in `information_schema` after migration. Never mark a migration applied before its DDL succeeds.

The application does not automatically run schema migrations at startup. Apply them as a deliberate database administration step before deploying code that depends on them.
