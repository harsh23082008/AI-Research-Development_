# Development plan and current status

## Review feedback addressed in this update

The review requested stronger data management, cleaner modular integration, and detailed setup/execution documentation. This update adds a forward-only schema migration path and migration ledger, enforces a cross-table project/dataset invariant for training jobs, extracts resource/usage/experiment SQL into DAO classes, and adds setup, architecture, and data-model documentation.

## Implemented baseline

- Java 17 target Maven WAR using Jakarta Servlet/JSP, JDBC, MySQL 8 and Tomcat 10.1+/11.
- InnoDB schema for users, projects, memberships, datasets, training jobs, experiments/logs, resources/usage, project comments, notifications and activity logs.
- Role protected login, BCrypt hashes, session renewal, CSRF checks, and admin/researcher workflows.
- Project membership access checks for dataset, training, experiment and collaboration operations.
- Private file upload/download and asynchronous training simulation with bounded executor.
- Readable documentation for fresh setup, local execution, architecture/module boundaries, data relationships, schema migration, smoke workflows, and troubleshooting.

## Changes in this review response

- Added `ResourceDao`, `UsageDao`, and `ExperimentDao`; moved persistence SQL out of their corresponding servlet controllers.
- Added `schema_migrations` tracking and V2 schema enforcement: a training job's dataset must belong to the same project.
- Added a V1-to-V2 migration with an integrity diagnostic and explicit foreign-key verification guidance.
- Rewrote README and added `docs/ARCHITECTURE.md`, `docs/DATA_MODEL.md`, and `docs/LOCAL_SETUP.md`.

## Remaining work / known limitations

- Profile and collaboration servlets still contain SQL and should be extracted to DAOs/services in a later modularization pass.
- Several DAO/view boundaries still use maps rather than typed DTOs; convert high-traffic workflows to named Java models as they evolve.
- Notifications and activity-log tables exist, but complete user-facing workflows are not implemented.
- Experiment comparison/edit/delete/log UI, richer usage filters/charts/recording UI, email recovery, real ML runner integration, and deployment automation remain future work.
- Training metrics are synthetic. It does not run a real model or consume actual GPUs.
- No automated integration suite currently verifies MySQL transactions, servlet authorization, uploads, or background cancellation. Use the manual smoke checklist in `docs/LOCAL_SETUP.md` and report only observed results.

## Verification

- `mvn clean package` succeeds after the DAO and documentation changes.
- Existing unit suite: 2 tests, 0 failures, 0 errors.
- Maven produced `target/research-platform.war` targeting Java 17.
- MySQL schema migration was not applied to a live database during this update. Review and run it following the backup and preflight instructions in `docs/DATA_MODEL.md` before deploying to a database created from the older V1 schema.
- Full feature acceptance needs the local MySQL/Tomcat smoke checks described in `docs/LOCAL_SETUP.md`.
