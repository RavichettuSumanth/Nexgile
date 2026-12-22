-- =====================================================================
-- Nexgile FactoryIQ  -  MySQL 8 schema   (GENERATED from the entity spec; safe to re-run)
-- Re-running drops and re-creates every table, so it also resets the data.
-- Run create_database.sql first (once), then run this file while connected to factoryiq_db.
-- =====================================================================
SET FOREIGN_KEY_CHECKS = 0;

-- Drop existing tables
DROP TABLE IF EXISTS saved_reports;
DROP TABLE IF EXISTS saved_views;
DROP TABLE IF EXISTS knowledge_articles;
DROP TABLE IF EXISTS attachments;
DROP TABLE IF EXISTS comm_messages;
DROP TABLE IF EXISTS comm_threads;
DROP TABLE IF EXISTS approvals;
DROP TABLE IF EXISTS notifications;
DROP TABLE IF EXISTS eol_notices;
DROP TABLE IF EXISTS spare_part_orders;
DROP TABLE IF EXISTS spare_parts;
DROP TABLE IF EXISTS warranty_claims;
DROP TABLE IF EXISTS repair_cases;
DROP TABLE IF EXISTS rmas;
DROP TABLE IF EXISTS forecasts;
DROP TABLE IF EXISTS shipment_events;
DROP TABLE IF EXISTS shipments;
DROP TABLE IF EXISTS inventory_items;
DROP TABLE IF EXISTS purchase_orders;
DROP TABLE IF EXISTS spc_measurements;
DROP TABLE IF EXISTS calibration_records;
DROP TABLE IF EXISTS audit_findings;
DROP TABLE IF EXISTS audits;
DROP TABLE IF EXISTS eight_ds;
DROP TABLE IF EXISTS capas;
DROP TABLE IF EXISTS ncrs;
DROP TABLE IF EXISTS certifications;
DROP TABLE IF EXISTS test_results;
DROP TABLE IF EXISTS ecos;
DROP TABLE IF EXISTS revisions;
DROP TABLE IF EXISTS documents;
DROP TABLE IF EXISTS bom_items;
DROP TABLE IF EXISTS boms;
DROP TABLE IF EXISTS stage_gates;
DROP TABLE IF EXISTS site_transfers;
DROP TABLE IF EXISTS production_lines;
DROP TABLE IF EXISTS inspection_results;
DROP TABLE IF EXISTS production_records;
DROP TABLE IF EXISTS operations;
DROP TABLE IF EXISTS work_orders;
DROP TABLE IF EXISTS status_history;
DROP TABLE IF EXISTS milestones;
DROP TABLE IF EXISTS projects;
DROP TABLE IF EXISTS programs;
DROP TABLE IF EXISTS suppliers;
DROP TABLE IF EXISTS users;
DROP TABLE IF EXISTS sites;
DROP TABLE IF EXISTS customer_accounts;
DROP TABLE IF EXISTS roles;

CREATE TABLE roles (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  code VARCHAR(40) NOT NULL,
  name VARCHAR(120) NOT NULL,
  internal TINYINT(1) DEFAULT 0,
  description VARCHAR(500),
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
CREATE TABLE customer_accounts (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  name VARCHAR(150) NOT NULL,
  code VARCHAR(30) NOT NULL,
  industry VARCHAR(100),
  country VARCHAR(80),
  contact_name VARCHAR(120),
  contact_email VARCHAR(150),
  status VARCHAR(30) DEFAULT 'ACTIVE',
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
CREATE TABLE sites (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  name VARCHAR(150) NOT NULL,
  code VARCHAR(30) NOT NULL,
  city VARCHAR(100),
  country VARCHAR(80),
  capacity_per_day INT DEFAULT 0,
  status VARCHAR(30) DEFAULT 'ACTIVE',
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
CREATE TABLE users (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  username VARCHAR(60) NOT NULL,
  email VARCHAR(150) NOT NULL,
  password_hash VARCHAR(255) NOT NULL,
  full_name VARCHAR(150) NOT NULL,
  role_id BIGINT NOT NULL,
  customer_id BIGINT,
  site_id BIGINT,
  active TINYINT(1) DEFAULT 1,
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_users_role_id FOREIGN KEY (role_id) REFERENCES roles(id),
  CONSTRAINT fk_users_customer_id FOREIGN KEY (customer_id) REFERENCES customer_accounts(id),
  CONSTRAINT fk_users_site_id FOREIGN KEY (site_id) REFERENCES sites(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
CREATE TABLE suppliers (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  name VARCHAR(150) NOT NULL,
  code VARCHAR(30) NOT NULL,
  country VARCHAR(80),
  contact_email VARCHAR(150),
  rating INT DEFAULT 0,
  on_time_pct INT DEFAULT 0,
  quality_pct INT DEFAULT 0,
  avg_lead_days INT DEFAULT 0,
  status VARCHAR(30) DEFAULT 'APPROVED',
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
CREATE TABLE programs (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  customer_id BIGINT,
  name VARCHAR(150) NOT NULL,
  code VARCHAR(30) NOT NULL,
  owner_name VARCHAR(120),
  stage VARCHAR(30) DEFAULT 'NPI',
  health VARCHAR(20) DEFAULT 'GREEN',
  status VARCHAR(30) DEFAULT 'ACTIVE',
  description TEXT,
  start_date DATE,
  end_date DATE,
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_programs_customer_id FOREIGN KEY (customer_id) REFERENCES customer_accounts(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
CREATE TABLE projects (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  customer_id BIGINT,
  program_id BIGINT,
  site_id BIGINT,
  name VARCHAR(150) NOT NULL,
  code VARCHAR(30) NOT NULL,
  stage VARCHAR(30) DEFAULT 'NPI',
  health VARCHAR(20) DEFAULT 'GREEN',
  status VARCHAR(30) DEFAULT 'ACTIVE',
  owner_name VARCHAR(120),
  planned_progress INT DEFAULT 0,
  actual_progress INT DEFAULT 0,
  start_date DATE,
  end_date DATE,
  delay_reason VARCHAR(300),
  critical_path TINYINT(1) DEFAULT 0,
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_projects_customer_id FOREIGN KEY (customer_id) REFERENCES customer_accounts(id),
  CONSTRAINT fk_projects_program_id FOREIGN KEY (program_id) REFERENCES programs(id),
  CONSTRAINT fk_projects_site_id FOREIGN KEY (site_id) REFERENCES sites(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
CREATE TABLE milestones (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  customer_id BIGINT,
  project_id BIGINT NOT NULL,
  name VARCHAR(150) NOT NULL,
  planned_start DATE,
  planned_end DATE,
  actual_start DATE,
  actual_end DATE,
  progress INT DEFAULT 0,
  status VARCHAR(30) DEFAULT 'PLANNED',
  depends_on_id BIGINT,
  critical TINYINT(1) DEFAULT 0,
  delay_reason VARCHAR(300),
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_milestones_customer_id FOREIGN KEY (customer_id) REFERENCES customer_accounts(id),
  CONSTRAINT fk_milestones_project_id FOREIGN KEY (project_id) REFERENCES projects(id),
  CONSTRAINT fk_milestones_depends_on_id FOREIGN KEY (depends_on_id) REFERENCES milestones(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
CREATE TABLE status_history (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  customer_id BIGINT,
  entity_type VARCHAR(60) NOT NULL,
  entity_id BIGINT NOT NULL,
  old_status VARCHAR(60),
  new_status VARCHAR(60),
  note VARCHAR(300),
  changed_by VARCHAR(120),
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_status_history_customer_id FOREIGN KEY (customer_id) REFERENCES customer_accounts(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
CREATE TABLE work_orders (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  customer_id BIGINT,
  wo_number VARCHAR(40) NOT NULL,
  project_id BIGINT,
  site_id BIGINT,
  product VARCHAR(150),
  qty_planned INT DEFAULT 0,
  qty_completed INT DEFAULT 0,
  status VARCHAR(30) DEFAULT 'PLANNED',
  line_name VARCHAR(60),
  shift_name VARCHAR(30),
  start_date DATE,
  due_date DATE,
  throughput_per_hr DECIMAL(14,2),
  cycle_time_sec INT,
  bottleneck TINYINT(1) DEFAULT 0,
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_work_orders_customer_id FOREIGN KEY (customer_id) REFERENCES customer_accounts(id),
  CONSTRAINT fk_work_orders_project_id FOREIGN KEY (project_id) REFERENCES projects(id),
  CONSTRAINT fk_work_orders_site_id FOREIGN KEY (site_id) REFERENCES sites(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
CREATE TABLE operations (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  customer_id BIGINT,
  work_order_id BIGINT NOT NULL,
  name VARCHAR(120) NOT NULL,
  station VARCHAR(60),
  sequence_no INT DEFAULT 1,
  status VARCHAR(30) DEFAULT 'PENDING',
  progress INT DEFAULT 0,
  cycle_time_sec INT,
  bottleneck TINYINT(1) DEFAULT 0,
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_operations_customer_id FOREIGN KEY (customer_id) REFERENCES customer_accounts(id),
  CONSTRAINT fk_operations_work_order_id FOREIGN KEY (work_order_id) REFERENCES work_orders(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
CREATE TABLE production_records (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  customer_id BIGINT,
  site_id BIGINT NOT NULL,
  work_order_id BIGINT,
  record_date DATE NOT NULL,
  shift_name VARCHAR(30),
  line_name VARCHAR(60),
  planned_output INT DEFAULT 0,
  actual_output INT DEFAULT 0,
  good_units INT DEFAULT 0,
  rework_units INT DEFAULT 0,
  wip INT DEFAULT 0,
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_production_records_customer_id FOREIGN KEY (customer_id) REFERENCES customer_accounts(id),
  CONSTRAINT fk_production_records_site_id FOREIGN KEY (site_id) REFERENCES sites(id),
  CONSTRAINT fk_production_records_work_order_id FOREIGN KEY (work_order_id) REFERENCES work_orders(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
CREATE TABLE inspection_results (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  customer_id BIGINT,
  site_id BIGINT,
  work_order_id BIGINT,
  inspection_method VARCHAR(30) NOT NULL,
  defect_mode VARCHAR(100),
  inspected INT DEFAULT 0,
  defects INT DEFAULT 0,
  result_date DATE,
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_inspection_results_customer_id FOREIGN KEY (customer_id) REFERENCES customer_accounts(id),
  CONSTRAINT fk_inspection_results_site_id FOREIGN KEY (site_id) REFERENCES sites(id),
  CONSTRAINT fk_inspection_results_work_order_id FOREIGN KEY (work_order_id) REFERENCES work_orders(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
CREATE TABLE production_lines (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  site_id BIGINT NOT NULL,
  name VARCHAR(60) NOT NULL,
  capacity_per_shift INT DEFAULT 0,
  utilization INT DEFAULT 0,
  status VARCHAR(30) DEFAULT 'RUNNING',
  constraint_note VARCHAR(300),
  last_changeover_mins INT DEFAULT 0,
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_production_lines_site_id FOREIGN KEY (site_id) REFERENCES sites(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
CREATE TABLE site_transfers (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  customer_id BIGINT,
  work_order_id BIGINT,
  from_site_id BIGINT,
  to_site_id BIGINT,
  status VARCHAR(30) DEFAULT 'PLANNED',
  note VARCHAR(300),
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_site_transfers_customer_id FOREIGN KEY (customer_id) REFERENCES customer_accounts(id),
  CONSTRAINT fk_site_transfers_work_order_id FOREIGN KEY (work_order_id) REFERENCES work_orders(id),
  CONSTRAINT fk_site_transfers_from_site_id FOREIGN KEY (from_site_id) REFERENCES sites(id),
  CONSTRAINT fk_site_transfers_to_site_id FOREIGN KEY (to_site_id) REFERENCES sites(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
CREATE TABLE stage_gates (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  customer_id BIGINT,
  project_id BIGINT NOT NULL,
  gate_name VARCHAR(120) NOT NULL,
  gate_type VARCHAR(40) DEFAULT 'DESIGN_REVIEW',
  status VARCHAR(30) DEFAULT 'PENDING',
  approver VARCHAR(120),
  due_date DATE,
  iteration INT DEFAULT 1,
  notes TEXT,
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_stage_gates_customer_id FOREIGN KEY (customer_id) REFERENCES customer_accounts(id),
  CONSTRAINT fk_stage_gates_project_id FOREIGN KEY (project_id) REFERENCES projects(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
CREATE TABLE boms (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  customer_id BIGINT,
  project_id BIGINT,
  name VARCHAR(150) NOT NULL,
  revision VARCHAR(20) DEFAULT 'A',
  status VARCHAR(30) DEFAULT 'DRAFT',
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_boms_customer_id FOREIGN KEY (customer_id) REFERENCES customer_accounts(id),
  CONSTRAINT fk_boms_project_id FOREIGN KEY (project_id) REFERENCES projects(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
CREATE TABLE bom_items (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  customer_id BIGINT,
  bom_id BIGINT NOT NULL,
  part_number VARCHAR(60) NOT NULL,
  description VARCHAR(200),
  qty INT DEFAULT 1,
  lifecycle VARCHAR(30) DEFAULT 'ACTIVE',
  available_qty INT DEFAULT 0,
  supplier_id BIGINT,
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_bom_items_customer_id FOREIGN KEY (customer_id) REFERENCES customer_accounts(id),
  CONSTRAINT fk_bom_items_bom_id FOREIGN KEY (bom_id) REFERENCES boms(id),
  CONSTRAINT fk_bom_items_supplier_id FOREIGN KEY (supplier_id) REFERENCES suppliers(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
CREATE TABLE documents (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  customer_id BIGINT,
  project_id BIGINT,
  title VARCHAR(200) NOT NULL,
  category VARCHAR(40) NOT NULL,
  version VARCHAR(20) DEFAULT '1.0',
  status VARCHAR(30) DEFAULT 'DRAFT',
  file_name VARCHAR(255),
  stored_name VARCHAR(255),
  content_type VARCHAR(120),
  size_bytes BIGINT,
  uploaded_by VARCHAR(120),
  baseline TINYINT(1) DEFAULT 0,
  viewer_type VARCHAR(30) DEFAULT 'NONE',
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_documents_customer_id FOREIGN KEY (customer_id) REFERENCES customer_accounts(id),
  CONSTRAINT fk_documents_project_id FOREIGN KEY (project_id) REFERENCES projects(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
CREATE TABLE revisions (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  customer_id BIGINT,
  document_id BIGINT NOT NULL,
  revision_label VARCHAR(30) NOT NULL,
  change_summary TEXT,
  created_by VARCHAR(120),
  file_name VARCHAR(255),
  stored_name VARCHAR(255),
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_revisions_customer_id FOREIGN KEY (customer_id) REFERENCES customer_accounts(id),
  CONSTRAINT fk_revisions_document_id FOREIGN KEY (document_id) REFERENCES documents(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
CREATE TABLE ecos (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  customer_id BIGINT,
  eco_number VARCHAR(40) NOT NULL,
  project_id BIGINT,
  kind VARCHAR(10) DEFAULT 'ECO',
  title VARCHAR(200) NOT NULL,
  status VARCHAR(30) DEFAULT 'OPEN',
  impact_summary TEXT,
  requested_by VARCHAR(120),
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_ecos_customer_id FOREIGN KEY (customer_id) REFERENCES customer_accounts(id),
  CONSTRAINT fk_ecos_project_id FOREIGN KEY (project_id) REFERENCES projects(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
CREATE TABLE test_results (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  customer_id BIGINT,
  project_id BIGINT,
  name VARCHAR(200) NOT NULL,
  kind VARCHAR(30) DEFAULT 'TEST_RESULT',
  result VARCHAR(30) DEFAULT 'PENDING',
  result_date DATE,
  notes TEXT,
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_test_results_customer_id FOREIGN KEY (customer_id) REFERENCES customer_accounts(id),
  CONSTRAINT fk_test_results_project_id FOREIGN KEY (project_id) REFERENCES projects(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
CREATE TABLE certifications (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  name VARCHAR(200) NOT NULL,
  standard VARCHAR(60) NOT NULL,
  site_id BIGINT,
  certificate_no VARCHAR(80),
  issue_date DATE,
  expiry_date DATE,
  status VARCHAR(30) DEFAULT 'VALID',
  renewal_task VARCHAR(300),
  document_id BIGINT,
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_certifications_site_id FOREIGN KEY (site_id) REFERENCES sites(id),
  CONSTRAINT fk_certifications_document_id FOREIGN KEY (document_id) REFERENCES documents(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
CREATE TABLE ncrs (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  customer_id BIGINT,
  ncr_number VARCHAR(40) NOT NULL,
  project_id BIGINT,
  work_order_id BIGINT,
  title VARCHAR(200) NOT NULL,
  description TEXT,
  severity VARCHAR(20) DEFAULT 'MINOR',
  status VARCHAR(30) DEFAULT 'OPEN',
  containment TEXT,
  root_cause TEXT,
  five_why TEXT,
  fishbone TEXT,
  detected_date DATE,
  escaped_to_customer TINYINT(1) DEFAULT 0,
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_ncrs_customer_id FOREIGN KEY (customer_id) REFERENCES customer_accounts(id),
  CONSTRAINT fk_ncrs_project_id FOREIGN KEY (project_id) REFERENCES projects(id),
  CONSTRAINT fk_ncrs_work_order_id FOREIGN KEY (work_order_id) REFERENCES work_orders(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
CREATE TABLE capas (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  customer_id BIGINT,
  capa_number VARCHAR(40) NOT NULL,
  ncr_id BIGINT,
  kind VARCHAR(30) DEFAULT 'CORRECTIVE',
  action_plan TEXT,
  owner_name VARCHAR(120),
  due_date DATE,
  status VARCHAR(30) DEFAULT 'OPEN',
  effectiveness_verified TINYINT(1) DEFAULT 0,
  effectiveness_notes TEXT,
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_capas_customer_id FOREIGN KEY (customer_id) REFERENCES customer_accounts(id),
  CONSTRAINT fk_capas_ncr_id FOREIGN KEY (ncr_id) REFERENCES ncrs(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
CREATE TABLE eight_ds (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  customer_id BIGINT,
  ncr_id BIGINT,
  title VARCHAR(200) NOT NULL,
  status VARCHAR(30) DEFAULT 'OPEN',
  d1_team VARCHAR(300),
  d2_problem TEXT,
  d3_containment TEXT,
  d4_root_cause TEXT,
  d5_corrective TEXT,
  d6_implementation TEXT,
  d7_prevention TEXT,
  d8_recognition TEXT,
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_eight_ds_customer_id FOREIGN KEY (customer_id) REFERENCES customer_accounts(id),
  CONSTRAINT fk_eight_ds_ncr_id FOREIGN KEY (ncr_id) REFERENCES ncrs(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
CREATE TABLE audits (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  customer_id BIGINT,
  site_id BIGINT,
  name VARCHAR(200) NOT NULL,
  kind VARCHAR(30) DEFAULT 'INTERNAL',
  audit_date DATE,
  status VARCHAR(30) DEFAULT 'SCHEDULED',
  checklist TEXT,
  notes TEXT,
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_audits_customer_id FOREIGN KEY (customer_id) REFERENCES customer_accounts(id),
  CONSTRAINT fk_audits_site_id FOREIGN KEY (site_id) REFERENCES sites(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
CREATE TABLE audit_findings (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  customer_id BIGINT,
  audit_id BIGINT NOT NULL,
  description TEXT NOT NULL,
  severity VARCHAR(20) DEFAULT 'MINOR',
  status VARCHAR(30) DEFAULT 'OPEN',
  closed_date DATE,
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_audit_findings_customer_id FOREIGN KEY (customer_id) REFERENCES customer_accounts(id),
  CONSTRAINT fk_audit_findings_audit_id FOREIGN KEY (audit_id) REFERENCES audits(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
CREATE TABLE calibration_records (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  site_id BIGINT,
  instrument VARCHAR(150) NOT NULL,
  kind VARCHAR(30) DEFAULT 'CALIBRATION',
  last_date DATE,
  due_date DATE,
  result_value DECIMAL(14,2),
  status VARCHAR(30) DEFAULT 'VALID',
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_calibration_records_site_id FOREIGN KEY (site_id) REFERENCES sites(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
CREATE TABLE spc_measurements (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  customer_id BIGINT,
  project_id BIGINT,
  characteristic VARCHAR(120) NOT NULL,
  subgroup_no INT DEFAULT 1,
  measured_value DECIMAL(14,4) NOT NULL,
  usl DECIMAL(14,4),
  lsl DECIMAL(14,4),
  measured_at DATETIME,
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_spc_measurements_customer_id FOREIGN KEY (customer_id) REFERENCES customer_accounts(id),
  CONSTRAINT fk_spc_measurements_project_id FOREIGN KEY (project_id) REFERENCES projects(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
CREATE TABLE purchase_orders (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  customer_id BIGINT,
  po_number VARCHAR(40) NOT NULL,
  supplier_id BIGINT NOT NULL,
  project_id BIGINT,
  part_number VARCHAR(60),
  qty INT DEFAULT 0,
  unit_price DECIMAL(14,2),
  status VARCHAR(30) DEFAULT 'OPEN',
  order_date DATE,
  promised_date DATE,
  received_date DATE,
  incoming_inspection VARCHAR(30) DEFAULT 'PENDING',
  lead_time_days INT,
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_purchase_orders_customer_id FOREIGN KEY (customer_id) REFERENCES customer_accounts(id),
  CONSTRAINT fk_purchase_orders_supplier_id FOREIGN KEY (supplier_id) REFERENCES suppliers(id),
  CONSTRAINT fk_purchase_orders_project_id FOREIGN KEY (project_id) REFERENCES projects(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
CREATE TABLE inventory_items (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  customer_id BIGINT,
  part_number VARCHAR(60) NOT NULL,
  description VARCHAR(200),
  site_id BIGINT,
  bin_location VARCHAR(40),
  lot_number VARCHAR(60),
  on_hand INT DEFAULT 0,
  allocated INT DEFAULT 0,
  consignment_qty INT DEFAULT 0,
  min_qty INT DEFAULT 0,
  max_qty INT DEFAULT 0,
  lifecycle VARCHAR(30) DEFAULT 'ACTIVE',
  alternate_part VARCHAR(60),
  last_time_buy_qty INT,
  redesign_status VARCHAR(100),
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_inventory_items_customer_id FOREIGN KEY (customer_id) REFERENCES customer_accounts(id),
  CONSTRAINT fk_inventory_items_site_id FOREIGN KEY (site_id) REFERENCES sites(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
CREATE TABLE shipments (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  customer_id BIGINT,
  shipment_no VARCHAR(40) NOT NULL,
  project_id BIGINT,
  direction VARCHAR(20) DEFAULT 'OUTBOUND',
  carrier VARCHAR(80),
  tracking_no VARCHAR(80),
  origin VARCHAR(120),
  destination VARCHAR(120),
  status VARCHAR(30) DEFAULT 'IN_TRANSIT',
  customs_status VARCHAR(30) DEFAULT 'NOT_REQUIRED',
  eta DATE,
  shipped_date DATE,
  delivered_date DATE,
  exception_note VARCHAR(300),
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_shipments_customer_id FOREIGN KEY (customer_id) REFERENCES customer_accounts(id),
  CONSTRAINT fk_shipments_project_id FOREIGN KEY (project_id) REFERENCES projects(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
CREATE TABLE shipment_events (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  customer_id BIGINT,
  shipment_id BIGINT NOT NULL,
  event_name VARCHAR(150) NOT NULL,
  location VARCHAR(120),
  event_time DATETIME,
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_shipment_events_customer_id FOREIGN KEY (customer_id) REFERENCES customer_accounts(id),
  CONSTRAINT fk_shipment_events_shipment_id FOREIGN KEY (shipment_id) REFERENCES shipments(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
CREATE TABLE forecasts (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  customer_id BIGINT,
  project_id BIGINT,
  part_number VARCHAR(60) NOT NULL,
  forecast_period VARCHAR(20) NOT NULL,
  forecast_qty INT DEFAULT 0,
  mrp_qty INT DEFAULT 0,
  committed_qty INT DEFAULT 0,
  actual_qty INT,
  status VARCHAR(30) DEFAULT 'SUBMITTED',
  uploaded_by VARCHAR(120),
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_forecasts_customer_id FOREIGN KEY (customer_id) REFERENCES customer_accounts(id),
  CONSTRAINT fk_forecasts_project_id FOREIGN KEY (project_id) REFERENCES projects(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
CREATE TABLE rmas (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  customer_id BIGINT,
  rma_number VARCHAR(40) NOT NULL,
  serial_number VARCHAR(80),
  product VARCHAR(150),
  reason_code VARCHAR(40),
  description TEXT,
  status VARCHAR(30) DEFAULT 'REQUESTED',
  inbound_tracking VARCHAR(80),
  outbound_tracking VARCHAR(80),
  label_code VARCHAR(60),
  triage_route VARCHAR(80),
  warranty_status VARCHAR(30),
  requested_date DATE,
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_rmas_customer_id FOREIGN KEY (customer_id) REFERENCES customer_accounts(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
CREATE TABLE repair_cases (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  customer_id BIGINT,
  rma_id BIGINT NOT NULL,
  diagnostics TEXT,
  quote_amount DECIMAL(14,2),
  quote_status VARCHAR(30) DEFAULT 'NONE',
  repair_actions TEXT,
  final_test_result VARCHAR(60),
  status VARCHAR(30) DEFAULT 'OPEN',
  outbound_tracking VARCHAR(80),
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_repair_cases_customer_id FOREIGN KEY (customer_id) REFERENCES customer_accounts(id),
  CONSTRAINT fk_repair_cases_rma_id FOREIGN KEY (rma_id) REFERENCES rmas(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
CREATE TABLE warranty_claims (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  customer_id BIGINT,
  claim_number VARCHAR(40) NOT NULL,
  rma_id BIGINT,
  product VARCHAR(150),
  failure_mode VARCHAR(120),
  coverage VARCHAR(30) DEFAULT 'IN_WARRANTY',
  status VARCHAR(30) DEFAULT 'SUBMITTED',
  amount DECIMAL(14,2),
  approver VARCHAR(120),
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_warranty_claims_customer_id FOREIGN KEY (customer_id) REFERENCES customer_accounts(id),
  CONSTRAINT fk_warranty_claims_rma_id FOREIGN KEY (rma_id) REFERENCES rmas(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
CREATE TABLE spare_parts (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  part_number VARCHAR(60) NOT NULL,
  name VARCHAR(150) NOT NULL,
  cross_reference VARCHAR(120),
  stock_qty INT DEFAULT 0,
  price DECIMAL(14,2),
  lifecycle VARCHAR(30) DEFAULT 'ACTIVE',
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
CREATE TABLE spare_part_orders (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  customer_id BIGINT,
  order_number VARCHAR(40) NOT NULL,
  spare_part_id BIGINT NOT NULL,
  qty INT DEFAULT 1,
  status VARCHAR(30) DEFAULT 'ORDERED',
  tracking_no VARCHAR(80),
  ordered_date DATE,
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_spare_part_orders_customer_id FOREIGN KEY (customer_id) REFERENCES customer_accounts(id),
  CONSTRAINT fk_spare_part_orders_spare_part_id FOREIGN KEY (spare_part_id) REFERENCES spare_parts(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
CREATE TABLE eol_notices (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  customer_id BIGINT,
  part_number VARCHAR(60) NOT NULL,
  title VARCHAR(200) NOT NULL,
  notice_date DATE,
  last_time_buy_date DATE,
  ltb_qty INT,
  storage_plan VARCHAR(300),
  consignment_qty INT,
  migration_plan TEXT,
  status VARCHAR(30) DEFAULT 'ANNOUNCED',
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_eol_notices_customer_id FOREIGN KEY (customer_id) REFERENCES customer_accounts(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
CREATE TABLE notifications (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  customer_id BIGINT,
  user_id BIGINT,
  kind VARCHAR(40),
  title VARCHAR(200) NOT NULL,
  message TEXT,
  link VARCHAR(200),
  read_flag TINYINT(1) DEFAULT 0,
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_notifications_customer_id FOREIGN KEY (customer_id) REFERENCES customer_accounts(id),
  CONSTRAINT fk_notifications_user_id FOREIGN KEY (user_id) REFERENCES users(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
CREATE TABLE approvals (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  customer_id BIGINT,
  entity_type VARCHAR(60) NOT NULL,
  entity_id BIGINT,
  title VARCHAR(200) NOT NULL,
  requested_by VARCHAR(120),
  approver_role VARCHAR(40),
  status VARCHAR(30) DEFAULT 'PENDING',
  decision_note VARCHAR(300),
  decided_by VARCHAR(120),
  decided_at DATETIME,
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_approvals_customer_id FOREIGN KEY (customer_id) REFERENCES customer_accounts(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
CREATE TABLE comm_threads (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  customer_id BIGINT,
  project_id BIGINT,
  subject VARCHAR(200) NOT NULL,
  created_by VARCHAR(120),
  status VARCHAR(30) DEFAULT 'OPEN',
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_comm_threads_customer_id FOREIGN KEY (customer_id) REFERENCES customer_accounts(id),
  CONSTRAINT fk_comm_threads_project_id FOREIGN KEY (project_id) REFERENCES projects(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
CREATE TABLE comm_messages (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  customer_id BIGINT,
  thread_id BIGINT NOT NULL,
  author VARCHAR(120),
  body TEXT NOT NULL,
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_comm_messages_customer_id FOREIGN KEY (customer_id) REFERENCES customer_accounts(id),
  CONSTRAINT fk_comm_messages_thread_id FOREIGN KEY (thread_id) REFERENCES comm_threads(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
CREATE TABLE attachments (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  customer_id BIGINT,
  owner_type VARCHAR(60) NOT NULL,
  owner_id BIGINT NOT NULL,
  file_name VARCHAR(255) NOT NULL,
  stored_name VARCHAR(255),
  content_type VARCHAR(120),
  size_bytes BIGINT,
  uploaded_by VARCHAR(120),
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_attachments_customer_id FOREIGN KEY (customer_id) REFERENCES customer_accounts(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
CREATE TABLE knowledge_articles (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  customer_id BIGINT,
  category VARCHAR(40) NOT NULL,
  title VARCHAR(200) NOT NULL,
  body TEXT,
  tags VARCHAR(200),
  audience VARCHAR(20) DEFAULT 'EXTERNAL',
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_knowledge_articles_customer_id FOREIGN KEY (customer_id) REFERENCES customer_accounts(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
CREATE TABLE saved_views (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  user_id BIGINT NOT NULL,
  name VARCHAR(120) NOT NULL,
  scope_name VARCHAR(60) NOT NULL,
  filters_json TEXT,
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_saved_views_user_id FOREIGN KEY (user_id) REFERENCES users(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
CREATE TABLE saved_reports (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  user_id BIGINT NOT NULL,
  name VARCHAR(150) NOT NULL,
  resource VARCHAR(60) NOT NULL,
  filters_json TEXT,
  schedule_type VARCHAR(20) DEFAULT 'NONE',
  share_token VARCHAR(80),
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_saved_reports_user_id FOREIGN KEY (user_id) REFERENCES users(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Indexes (foreign keys, status filters, unique business keys)
CREATE UNIQUE INDEX uq_roles_code ON roles(code);
CREATE INDEX idx_customer_accounts_status ON customer_accounts(status);
CREATE UNIQUE INDEX uq_customer_accounts_code ON customer_accounts(code);
CREATE INDEX idx_sites_status ON sites(status);
CREATE UNIQUE INDEX uq_sites_code ON sites(code);
CREATE INDEX idx_users_role_id ON users(role_id);
CREATE INDEX idx_users_customer_id ON users(customer_id);
CREATE INDEX idx_users_site_id ON users(site_id);
CREATE UNIQUE INDEX uq_users_username ON users(username);
CREATE UNIQUE INDEX uq_users_email ON users(email);
CREATE INDEX idx_suppliers_status ON suppliers(status);
CREATE INDEX idx_programs_customer_id ON programs(customer_id);
CREATE INDEX idx_programs_status ON programs(status);
CREATE INDEX idx_projects_customer_id ON projects(customer_id);
CREATE INDEX idx_projects_program_id ON projects(program_id);
CREATE INDEX idx_projects_site_id ON projects(site_id);
CREATE INDEX idx_projects_status ON projects(status);
CREATE INDEX idx_milestones_customer_id ON milestones(customer_id);
CREATE INDEX idx_milestones_project_id ON milestones(project_id);
CREATE INDEX idx_milestones_status ON milestones(status);
CREATE INDEX idx_milestones_depends_on_id ON milestones(depends_on_id);
CREATE INDEX idx_status_history_customer_id ON status_history(customer_id);
CREATE INDEX idx_work_orders_customer_id ON work_orders(customer_id);
CREATE INDEX idx_work_orders_project_id ON work_orders(project_id);
CREATE INDEX idx_work_orders_site_id ON work_orders(site_id);
CREATE INDEX idx_work_orders_status ON work_orders(status);
CREATE INDEX idx_operations_customer_id ON operations(customer_id);
CREATE INDEX idx_operations_work_order_id ON operations(work_order_id);
CREATE INDEX idx_operations_status ON operations(status);
CREATE INDEX idx_production_records_customer_id ON production_records(customer_id);
CREATE INDEX idx_production_records_site_id ON production_records(site_id);
CREATE INDEX idx_production_records_work_order_id ON production_records(work_order_id);
CREATE INDEX idx_inspection_results_customer_id ON inspection_results(customer_id);
CREATE INDEX idx_inspection_results_site_id ON inspection_results(site_id);
CREATE INDEX idx_inspection_results_work_order_id ON inspection_results(work_order_id);
CREATE INDEX idx_production_lines_site_id ON production_lines(site_id);
CREATE INDEX idx_production_lines_status ON production_lines(status);
CREATE INDEX idx_site_transfers_customer_id ON site_transfers(customer_id);
CREATE INDEX idx_site_transfers_work_order_id ON site_transfers(work_order_id);
CREATE INDEX idx_site_transfers_from_site_id ON site_transfers(from_site_id);
CREATE INDEX idx_site_transfers_to_site_id ON site_transfers(to_site_id);
CREATE INDEX idx_site_transfers_status ON site_transfers(status);
CREATE INDEX idx_stage_gates_customer_id ON stage_gates(customer_id);
CREATE INDEX idx_stage_gates_project_id ON stage_gates(project_id);
CREATE INDEX idx_stage_gates_status ON stage_gates(status);
CREATE INDEX idx_boms_customer_id ON boms(customer_id);
CREATE INDEX idx_boms_project_id ON boms(project_id);
CREATE INDEX idx_boms_status ON boms(status);
CREATE INDEX idx_bom_items_customer_id ON bom_items(customer_id);
CREATE INDEX idx_bom_items_bom_id ON bom_items(bom_id);
CREATE INDEX idx_bom_items_lifecycle ON bom_items(lifecycle);
CREATE INDEX idx_bom_items_supplier_id ON bom_items(supplier_id);
CREATE INDEX idx_documents_customer_id ON documents(customer_id);
CREATE INDEX idx_documents_project_id ON documents(project_id);
CREATE INDEX idx_documents_status ON documents(status);
CREATE INDEX idx_revisions_customer_id ON revisions(customer_id);
CREATE INDEX idx_revisions_document_id ON revisions(document_id);
CREATE INDEX idx_ecos_customer_id ON ecos(customer_id);
CREATE INDEX idx_ecos_project_id ON ecos(project_id);
CREATE INDEX idx_ecos_status ON ecos(status);
CREATE INDEX idx_test_results_customer_id ON test_results(customer_id);
CREATE INDEX idx_test_results_project_id ON test_results(project_id);
CREATE INDEX idx_certifications_site_id ON certifications(site_id);
CREATE INDEX idx_certifications_status ON certifications(status);
CREATE INDEX idx_certifications_document_id ON certifications(document_id);
CREATE INDEX idx_ncrs_customer_id ON ncrs(customer_id);
CREATE INDEX idx_ncrs_project_id ON ncrs(project_id);
CREATE INDEX idx_ncrs_work_order_id ON ncrs(work_order_id);
CREATE INDEX idx_ncrs_status ON ncrs(status);
CREATE INDEX idx_capas_customer_id ON capas(customer_id);
CREATE INDEX idx_capas_ncr_id ON capas(ncr_id);
CREATE INDEX idx_capas_status ON capas(status);
CREATE INDEX idx_eight_ds_customer_id ON eight_ds(customer_id);
CREATE INDEX idx_eight_ds_ncr_id ON eight_ds(ncr_id);
CREATE INDEX idx_eight_ds_status ON eight_ds(status);
CREATE INDEX idx_audits_customer_id ON audits(customer_id);
CREATE INDEX idx_audits_site_id ON audits(site_id);
CREATE INDEX idx_audits_status ON audits(status);
CREATE INDEX idx_audit_findings_customer_id ON audit_findings(customer_id);
CREATE INDEX idx_audit_findings_audit_id ON audit_findings(audit_id);
CREATE INDEX idx_audit_findings_status ON audit_findings(status);
CREATE INDEX idx_calibration_records_site_id ON calibration_records(site_id);
CREATE INDEX idx_calibration_records_status ON calibration_records(status);
CREATE INDEX idx_spc_measurements_customer_id ON spc_measurements(customer_id);
CREATE INDEX idx_spc_measurements_project_id ON spc_measurements(project_id);
CREATE INDEX idx_purchase_orders_customer_id ON purchase_orders(customer_id);
CREATE INDEX idx_purchase_orders_supplier_id ON purchase_orders(supplier_id);
CREATE INDEX idx_purchase_orders_project_id ON purchase_orders(project_id);
CREATE INDEX idx_purchase_orders_status ON purchase_orders(status);
CREATE INDEX idx_inventory_items_customer_id ON inventory_items(customer_id);
CREATE INDEX idx_inventory_items_site_id ON inventory_items(site_id);
CREATE INDEX idx_inventory_items_lifecycle ON inventory_items(lifecycle);
CREATE INDEX idx_shipments_customer_id ON shipments(customer_id);
CREATE INDEX idx_shipments_project_id ON shipments(project_id);
CREATE INDEX idx_shipments_status ON shipments(status);
CREATE INDEX idx_shipment_events_customer_id ON shipment_events(customer_id);
CREATE INDEX idx_shipment_events_shipment_id ON shipment_events(shipment_id);
CREATE INDEX idx_forecasts_customer_id ON forecasts(customer_id);
CREATE INDEX idx_forecasts_project_id ON forecasts(project_id);
CREATE INDEX idx_forecasts_status ON forecasts(status);
CREATE INDEX idx_rmas_customer_id ON rmas(customer_id);
CREATE INDEX idx_rmas_status ON rmas(status);
CREATE INDEX idx_repair_cases_customer_id ON repair_cases(customer_id);
CREATE INDEX idx_repair_cases_rma_id ON repair_cases(rma_id);
CREATE INDEX idx_repair_cases_status ON repair_cases(status);
CREATE INDEX idx_warranty_claims_customer_id ON warranty_claims(customer_id);
CREATE INDEX idx_warranty_claims_rma_id ON warranty_claims(rma_id);
CREATE INDEX idx_warranty_claims_status ON warranty_claims(status);
CREATE INDEX idx_spare_parts_lifecycle ON spare_parts(lifecycle);
CREATE INDEX idx_spare_part_orders_customer_id ON spare_part_orders(customer_id);
CREATE INDEX idx_spare_part_orders_spare_part_id ON spare_part_orders(spare_part_id);
CREATE INDEX idx_spare_part_orders_status ON spare_part_orders(status);
CREATE INDEX idx_eol_notices_customer_id ON eol_notices(customer_id);
CREATE INDEX idx_eol_notices_status ON eol_notices(status);
CREATE INDEX idx_notifications_customer_id ON notifications(customer_id);
CREATE INDEX idx_notifications_user_id ON notifications(user_id);
CREATE INDEX idx_approvals_customer_id ON approvals(customer_id);
CREATE INDEX idx_approvals_status ON approvals(status);
CREATE INDEX idx_comm_threads_customer_id ON comm_threads(customer_id);
CREATE INDEX idx_comm_threads_project_id ON comm_threads(project_id);
CREATE INDEX idx_comm_threads_status ON comm_threads(status);
CREATE INDEX idx_comm_messages_customer_id ON comm_messages(customer_id);
CREATE INDEX idx_comm_messages_thread_id ON comm_messages(thread_id);
CREATE INDEX idx_attachments_customer_id ON attachments(customer_id);
CREATE INDEX idx_knowledge_articles_customer_id ON knowledge_articles(customer_id);
CREATE INDEX idx_saved_views_user_id ON saved_views(user_id);
CREATE INDEX idx_saved_reports_user_id ON saved_reports(user_id);

SET FOREIGN_KEY_CHECKS = 1;

