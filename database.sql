CREATE DATABASE IF NOT EXISTS ai_research_platform CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
USE ai_research_platform;

-- Lightweight schema history. Add a migration row only after its DDL has succeeded.
CREATE TABLE IF NOT EXISTS schema_migrations (
  version VARCHAR(32) PRIMARY KEY,
  description VARCHAR(255) NOT NULL,
  installed_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

CREATE TABLE users (
  id BIGINT PRIMARY KEY AUTO_INCREMENT, full_name VARCHAR(120) NOT NULL,
  email VARCHAR(190) NOT NULL UNIQUE, password_hash VARCHAR(60) NOT NULL,
  role ENUM('ADMIN','RESEARCHER') NOT NULL DEFAULT 'RESEARCHER',
  status ENUM('ACTIVE','INACTIVE') NOT NULL DEFAULT 'ACTIVE',
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  INDEX idx_users_role_status(role,status)
) ENGINE=InnoDB;

CREATE TABLE resources (
  id BIGINT PRIMARY KEY AUTO_INCREMENT, name VARCHAR(140) NOT NULL, type ENUM('COMPUTE','GPU','CPU','STORAGE') NOT NULL,
  description TEXT, capacity DECIMAL(14,2) NOT NULL, available_capacity DECIMAL(14,2) NOT NULL,
  unit VARCHAR(32) NOT NULL, status ENUM('AVAILABLE','IN_USE','MAINTENANCE','RETIRED') NOT NULL DEFAULT 'AVAILABLE',
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP, updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  INDEX idx_resources_type_status(type,status), CHECK(capacity >= 0 AND available_capacity >= 0 AND available_capacity <= capacity)
) ENGINE=InnoDB;

CREATE TABLE projects (
  id BIGINT PRIMARY KEY AUTO_INCREMENT, title VARCHAR(180) NOT NULL, description TEXT,
  owner_id BIGINT NOT NULL, status ENUM('PLANNING','ACTIVE','COMPLETED','ON_HOLD','ARCHIVED') NOT NULL DEFAULT 'PLANNING',
  start_date DATE, end_date DATE, created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  CONSTRAINT fk_projects_owner FOREIGN KEY(owner_id) REFERENCES users(id) ON DELETE RESTRICT,
  INDEX idx_projects_status(status), INDEX idx_projects_owner(owner_id)
) ENGINE=InnoDB;
CREATE TABLE project_members (
  project_id BIGINT NOT NULL, user_id BIGINT NOT NULL, team_role ENUM('OWNER','LEAD','RESEARCHER','VIEWER') NOT NULL DEFAULT 'RESEARCHER',
  joined_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP, PRIMARY KEY(project_id,user_id),
  FOREIGN KEY(project_id) REFERENCES projects(id) ON DELETE CASCADE,
  FOREIGN KEY(user_id) REFERENCES users(id) ON DELETE CASCADE, INDEX idx_project_members_user(user_id)
) ENGINE=InnoDB;
CREATE TABLE datasets (
  id BIGINT PRIMARY KEY AUTO_INCREMENT, project_id BIGINT NOT NULL, uploaded_by BIGINT NOT NULL,
  name VARCHAR(180) NOT NULL, description TEXT, original_filename VARCHAR(255) NOT NULL,
  stored_filename VARCHAR(255) NOT NULL UNIQUE, file_size BIGINT NOT NULL, format VARCHAR(12) NOT NULL,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY(project_id) REFERENCES projects(id) ON DELETE CASCADE,
  FOREIGN KEY(uploaded_by) REFERENCES users(id) ON DELETE RESTRICT,
  INDEX idx_datasets_project(project_id), UNIQUE KEY uq_dataset_project_id(project_id,id), CHECK(file_size >= 0)
) ENGINE=InnoDB;
CREATE TABLE training_jobs (
  id BIGINT PRIMARY KEY AUTO_INCREMENT, project_id BIGINT NOT NULL, dataset_id BIGINT NOT NULL, created_by BIGINT NOT NULL,
  model_name VARCHAR(120) NOT NULL, epochs INT NOT NULL, learning_rate DECIMAL(12,8) NOT NULL,
  batch_size INT NOT NULL, optimizer VARCHAR(40) NOT NULL, loss_function VARCHAR(60) NOT NULL,
  status ENUM('QUEUED','RUNNING','COMPLETED','FAILED','CANCELLED') NOT NULL DEFAULT 'QUEUED',
  progress INT NOT NULL DEFAULT 0, metrics_json JSON NULL, failure_message VARCHAR(500),
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP, started_at TIMESTAMP NULL, completed_at TIMESTAMP NULL,
  FOREIGN KEY(project_id) REFERENCES projects(id) ON DELETE CASCADE,
  CONSTRAINT fk_jobs_project_dataset FOREIGN KEY(project_id,dataset_id) REFERENCES datasets(project_id,id) ON DELETE RESTRICT,
  FOREIGN KEY(created_by) REFERENCES users(id) ON DELETE RESTRICT,
  INDEX idx_jobs_status_created(status,created_at), CHECK(epochs BETWEEN 1 AND 1000), CHECK(progress BETWEEN 0 AND 100)
) ENGINE=InnoDB;
CREATE TABLE experiments (
  id BIGINT PRIMARY KEY AUTO_INCREMENT, project_id BIGINT NOT NULL, dataset_id BIGINT NULL, training_job_id BIGINT NULL,
  created_by BIGINT NOT NULL, name VARCHAR(180) NOT NULL, model_name VARCHAR(120) NOT NULL,
  parameters_json JSON NOT NULL, accuracy DECIMAL(8,6), loss DECIMAL(12,8), precision_score DECIMAL(8,6),
  recall_score DECIMAL(8,6), f1_score DECIMAL(8,6), status ENUM('PLANNED','RUNNING','COMPLETED','FAILED') NOT NULL DEFAULT 'PLANNED',
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY(project_id) REFERENCES projects(id) ON DELETE CASCADE,
  FOREIGN KEY(dataset_id) REFERENCES datasets(id) ON DELETE SET NULL,
  FOREIGN KEY(training_job_id) REFERENCES training_jobs(id) ON DELETE SET NULL,
  FOREIGN KEY(created_by) REFERENCES users(id) ON DELETE RESTRICT,
  INDEX idx_experiments_project(project_id,created_at)
) ENGINE=InnoDB;
CREATE TABLE experiment_logs (
  id BIGINT PRIMARY KEY AUTO_INCREMENT, experiment_id BIGINT NOT NULL, level ENUM('INFO','WARN','ERROR') NOT NULL DEFAULT 'INFO',
  message TEXT NOT NULL, created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY(experiment_id) REFERENCES experiments(id) ON DELETE CASCADE, INDEX idx_exp_logs(experiment_id,created_at)
) ENGINE=InnoDB;
CREATE TABLE resource_usage (
  id BIGINT PRIMARY KEY AUTO_INCREMENT, resource_id BIGINT NOT NULL, project_id BIGINT NULL, user_id BIGINT NULL,
  amount DECIMAL(14,2) NOT NULL, unit VARCHAR(32) NOT NULL, recorded_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY(resource_id) REFERENCES resources(id) ON DELETE RESTRICT,
  FOREIGN KEY(project_id) REFERENCES projects(id) ON DELETE SET NULL,
  FOREIGN KEY(user_id) REFERENCES users(id) ON DELETE SET NULL,
  INDEX idx_usage_time(recorded_at), INDEX idx_usage_project(project_id)
) ENGINE=InnoDB;
CREATE TABLE project_comments (
  id BIGINT PRIMARY KEY AUTO_INCREMENT, project_id BIGINT NOT NULL, user_id BIGINT NOT NULL, comment TEXT NOT NULL,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY(project_id) REFERENCES projects(id) ON DELETE CASCADE, FOREIGN KEY(user_id) REFERENCES users(id) ON DELETE CASCADE,
  INDEX idx_comments_project(project_id,created_at)
) ENGINE=InnoDB;
CREATE TABLE notifications (
  id BIGINT PRIMARY KEY AUTO_INCREMENT, user_id BIGINT NOT NULL, title VARCHAR(180) NOT NULL, body TEXT NOT NULL,
  read_at TIMESTAMP NULL, created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY(user_id) REFERENCES users(id) ON DELETE CASCADE, INDEX idx_notifications_user(user_id,read_at,created_at)
) ENGINE=InnoDB;
CREATE TABLE activity_logs (
  id BIGINT PRIMARY KEY AUTO_INCREMENT, actor_id BIGINT NULL, action VARCHAR(100) NOT NULL, entity_type VARCHAR(80) NOT NULL,
  entity_id BIGINT NULL, details JSON NULL, created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY(actor_id) REFERENCES users(id) ON DELETE SET NULL, INDEX idx_activity_time(created_at), INDEX idx_activity_actor(actor_id,created_at)
) ENGINE=InnoDB;

-- No public default credentials are inserted. Create the first admin using scripts/create-admin.sql
-- after generating a BCrypt hash with the application's secure setup utility.
INSERT INTO schema_migrations(version,description) VALUES
  ('V1','Initial normalized research platform schema'),
  ('V2','Enforce that every training job dataset belongs to its project')
ON DUPLICATE KEY UPDATE description=VALUES(description);
