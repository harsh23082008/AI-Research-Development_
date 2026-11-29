-- Upgrade an existing V1 database. Run once during a maintenance window.
-- First inspect the query below. Resolve any returned rows before applying the FK.
SELECT j.id AS job_id,j.project_id AS job_project_id,d.project_id AS dataset_project_id
FROM training_jobs j JOIN datasets d ON d.id=j.dataset_id
WHERE j.project_id<>d.project_id;

-- Resolve diagnostic rows before continuing. The new FK also rejects mismatches.
CREATE TABLE IF NOT EXISTS schema_migrations (
  version VARCHAR(32) PRIMARY KEY,
  description VARCHAR(255) NOT NULL,
  installed_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

ALTER TABLE datasets
  ADD UNIQUE KEY uq_dataset_project_id(project_id,id);

ALTER TABLE training_jobs
  DROP FOREIGN KEY training_jobs_ibfk_2,
  ADD CONSTRAINT fk_jobs_project_dataset
    FOREIGN KEY(project_id,dataset_id)
    REFERENCES datasets(project_id,id)
    ON DELETE RESTRICT;

INSERT INTO schema_migrations(version,description)
VALUES('V2','Enforce that every training job dataset belongs to its project');
