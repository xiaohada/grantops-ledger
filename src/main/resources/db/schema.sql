CREATE TABLE IF NOT EXISTS ops_source (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  create_by VARCHAR(64),
  create_time TIMESTAMP,
  update_by VARCHAR(64),
  update_time TIMESTAMP,
  del_flag CHAR(1) DEFAULT '0',
  source_code VARCHAR(64) NOT NULL,
  source_name VARCHAR(128) NOT NULL,
  source_type VARCHAR(32) NOT NULL,
  base_url VARCHAR(512),
  enabled INT DEFAULT 1,
  remark VARCHAR(255)
);

CREATE TABLE IF NOT EXISTS gf_round (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  create_by VARCHAR(64),
  create_time TIMESTAMP,
  update_by VARCHAR(64),
  update_time TIMESTAMP,
  del_flag CHAR(1) DEFAULT '0',
  round_code VARCHAR(64) NOT NULL,
  round_name VARCHAR(256) NOT NULL,
  chain VARCHAR(64),
  mechanism VARCHAR(64),
  matching_pool DECIMAL(24,8),
  currency VARCHAR(16) DEFAULT 'USD',
  start_time TIMESTAMP,
  end_time TIMESTAMP,
  status VARCHAR(32) DEFAULT 'DRAFT',
  source_id BIGINT,
  remark VARCHAR(512)
);

CREATE TABLE IF NOT EXISTS gf_project (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  create_by VARCHAR(64),
  create_time TIMESTAMP,
  update_by VARCHAR(64),
  update_time TIMESTAMP,
  del_flag CHAR(1) DEFAULT '0',
  project_code VARCHAR(64) NOT NULL,
  project_name VARCHAR(256) NOT NULL,
  owner_name VARCHAR(128),
  website VARCHAR(512),
  github_url VARCHAR(512),
  description CLOB,
  status VARCHAR(32) DEFAULT 'ACTIVE',
  source_id BIGINT
);

CREATE TABLE IF NOT EXISTS gf_contribution (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  create_by VARCHAR(64),
  create_time TIMESTAMP,
  update_by VARCHAR(64),
  update_time TIMESTAMP,
  del_flag CHAR(1) DEFAULT '0',
  round_id BIGINT NOT NULL,
  project_id BIGINT NOT NULL,
  donor_address VARCHAR(128),
  amount DECIMAL(24,8) NOT NULL,
  currency VARCHAR(16) DEFAULT 'USD',
  tx_hash VARCHAR(128),
  contributed_at TIMESTAMP,
  source_id BIGINT,
  remark VARCHAR(255)
);

CREATE UNIQUE INDEX IF NOT EXISTS uk_ops_source_code ON ops_source(source_code);
CREATE UNIQUE INDEX IF NOT EXISTS uk_gf_round_code ON gf_round(round_code);
CREATE UNIQUE INDEX IF NOT EXISTS uk_gf_project_code ON gf_project(project_code);
