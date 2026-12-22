# Database design

MySQL 8, database `factoryiq_db`, **49 tables**. Every table has `id` (BIGINT auto-increment PK), `created_at`, `updated_at`. Foreign keys are real constraints, so you cannot delete a row that other rows still use (the API answers 409).

**Customer segregation:** tables that hold customer data carry a `customer_id` column. The API adds `customer_id = <your customer>` to every query for customer-side users, so one customer can never read another's rows.

Files: `create_database.sql` (creates the DB), `factoryiq_schema.sql` (drops/creates tables + indexes), `sample_data.sql` (demo data).

## Tables

### `roles`
`code` varchar(40), `name` varchar(120), `internal` tinyint(1), `description` varchar(500)

### `customer_accounts`
`name` varchar(150), `code` varchar(30), `industry` varchar(100), `country` varchar(80), `contact_name` varchar(120), `contact_email` varchar(150), `status` varchar(30)

### `sites`
`name` varchar(150), `code` varchar(30), `city` varchar(100), `country` varchar(80), `capacity_per_day` int, `status` varchar(30)

### `users`
`username` varchar(60), `email` varchar(150), `password_hash` varchar(255), `full_name` varchar(150), `role_id` bigint, `customer_id` bigint, `site_id` bigint, `active` tinyint(1)

Foreign keys: role_id → roles; customer_id → customer_accounts; site_id → sites

### `suppliers`
`name` varchar(150), `code` varchar(30), `country` varchar(80), `contact_email` varchar(150), `rating` int, `on_time_pct` int, `quality_pct` int, `avg_lead_days` int, `status` varchar(30)

### `programs`
`customer_id` bigint, `name` varchar(150), `code` varchar(30), `owner_name` varchar(120), `stage` varchar(30), `health` varchar(20), `status` varchar(30), `description` text, `start_date` date, `end_date` date

Foreign keys: customer_id → customer_accounts

### `projects`
`customer_id` bigint, `program_id` bigint, `site_id` bigint, `name` varchar(150), `code` varchar(30), `stage` varchar(30), `health` varchar(20), `status` varchar(30), `owner_name` varchar(120), `planned_progress` int, `actual_progress` int, `start_date` date, `end_date` date, `delay_reason` varchar(300), `critical_path` tinyint(1)

Foreign keys: customer_id → customer_accounts; program_id → programs; site_id → sites

### `milestones`
`customer_id` bigint, `project_id` bigint, `name` varchar(150), `planned_start` date, `planned_end` date, `actual_start` date, `actual_end` date, `progress` int, `status` varchar(30), `depends_on_id` bigint, `critical` tinyint(1), `delay_reason` varchar(300)

Foreign keys: customer_id → customer_accounts; project_id → projects; depends_on_id → milestones

### `status_history`
`customer_id` bigint, `entity_type` varchar(60), `entity_id` bigint, `old_status` varchar(60), `new_status` varchar(60), `note` varchar(300), `changed_by` varchar(120)

Foreign keys: customer_id → customer_accounts

### `work_orders`
`customer_id` bigint, `wo_number` varchar(40), `project_id` bigint, `site_id` bigint, `product` varchar(150), `qty_planned` int, `qty_completed` int, `status` varchar(30), `line_name` varchar(60), `shift_name` varchar(30), `start_date` date, `due_date` date, `throughput_per_hr` decimal(14,2), `cycle_time_sec` int, `bottleneck` tinyint(1)

Foreign keys: customer_id → customer_accounts; project_id → projects; site_id → sites

### `operations`
`customer_id` bigint, `work_order_id` bigint, `name` varchar(120), `station` varchar(60), `sequence_no` int, `status` varchar(30), `progress` int, `cycle_time_sec` int, `bottleneck` tinyint(1)

Foreign keys: customer_id → customer_accounts; work_order_id → work_orders

### `production_records`
`customer_id` bigint, `site_id` bigint, `work_order_id` bigint, `record_date` date, `shift_name` varchar(30), `line_name` varchar(60), `planned_output` int, `actual_output` int, `good_units` int, `rework_units` int, `wip` int

Foreign keys: customer_id → customer_accounts; site_id → sites; work_order_id → work_orders

### `inspection_results`
`customer_id` bigint, `site_id` bigint, `work_order_id` bigint, `inspection_method` varchar(30), `defect_mode` varchar(100), `inspected` int, `defects` int, `result_date` date

Foreign keys: customer_id → customer_accounts; site_id → sites; work_order_id → work_orders

### `production_lines`
`site_id` bigint, `name` varchar(60), `capacity_per_shift` int, `utilization` int, `status` varchar(30), `last_changeover_mins` int

Foreign keys: site_id → sites

### `site_transfers`
`customer_id` bigint, `work_order_id` bigint, `from_site_id` bigint, `to_site_id` bigint, `status` varchar(30), `note` varchar(300)

Foreign keys: customer_id → customer_accounts; work_order_id → work_orders; from_site_id → sites; to_site_id → sites

### `stage_gates`
`customer_id` bigint, `project_id` bigint, `gate_name` varchar(120), `gate_type` varchar(40), `status` varchar(30), `approver` varchar(120), `due_date` date, `iteration` int, `notes` text

Foreign keys: customer_id → customer_accounts; project_id → projects

### `boms`
`customer_id` bigint, `project_id` bigint, `name` varchar(150), `revision` varchar(20), `status` varchar(30)

Foreign keys: customer_id → customer_accounts; project_id → projects

### `bom_items`
`customer_id` bigint, `bom_id` bigint, `part_number` varchar(60), `description` varchar(200), `qty` int, `lifecycle` varchar(30), `available_qty` int, `supplier_id` bigint

Foreign keys: customer_id → customer_accounts; bom_id → boms; supplier_id → suppliers

### `documents`
`customer_id` bigint, `project_id` bigint, `title` varchar(200), `category` varchar(40), `version` varchar(20), `status` varchar(30), `file_name` varchar(255), `stored_name` varchar(255), `content_type` varchar(120), `size_bytes` bigint, `uploaded_by` varchar(120), `baseline` tinyint(1), `viewer_type` varchar(30)

Foreign keys: customer_id → customer_accounts; project_id → projects

### `revisions`
`customer_id` bigint, `document_id` bigint, `revision_label` varchar(30), `change_summary` text, `created_by` varchar(120), `file_name` varchar(255), `stored_name` varchar(255)

Foreign keys: customer_id → customer_accounts; document_id → documents

### `ecos`
`customer_id` bigint, `eco_number` varchar(40), `project_id` bigint, `kind` varchar(10), `title` varchar(200), `status` varchar(30), `impact_summary` text, `requested_by` varchar(120)

Foreign keys: customer_id → customer_accounts; project_id → projects

### `test_results`
`customer_id` bigint, `project_id` bigint, `name` varchar(200), `kind` varchar(30), `result` varchar(30), `result_date` date, `notes` text

Foreign keys: customer_id → customer_accounts; project_id → projects

### `certifications`
`name` varchar(200), `standard` varchar(60), `site_id` bigint, `certificate_no` varchar(80), `issue_date` date, `expiry_date` date, `status` varchar(30), `renewal_task` varchar(300), `document_id` bigint

Foreign keys: site_id → sites; document_id → documents

### `ncrs`
`customer_id` bigint, `ncr_number` varchar(40), `project_id` bigint, `work_order_id` bigint, `title` varchar(200), `description` text, `severity` varchar(20), `status` varchar(30), `containment` text, `root_cause` text, `five_why` text, `fishbone` text, `detected_date` date, `escaped_to_customer` tinyint(1)

Foreign keys: customer_id → customer_accounts; project_id → projects; work_order_id → work_orders

### `capas`
`customer_id` bigint, `capa_number` varchar(40), `ncr_id` bigint, `kind` varchar(30), `action_plan` text, `owner_name` varchar(120), `due_date` date, `status` varchar(30), `effectiveness_verified` tinyint(1), `effectiveness_notes` text

Foreign keys: customer_id → customer_accounts; ncr_id → ncrs

### `eight_ds`
`customer_id` bigint, `ncr_id` bigint, `title` varchar(200), `status` varchar(30), `d1_team` varchar(300), `d2_problem` text, `d3_containment` text, `d4_root_cause` text, `d5_corrective` text, `d6_implementation` text, `d7_prevention` text, `d8_recognition` text

Foreign keys: customer_id → customer_accounts; ncr_id → ncrs

### `audits`
`customer_id` bigint, `site_id` bigint, `name` varchar(200), `kind` varchar(30), `audit_date` date, `status` varchar(30), `checklist` text, `notes` text

Foreign keys: customer_id → customer_accounts; site_id → sites

### `audit_findings`
`customer_id` bigint, `audit_id` bigint, `description` text, `severity` varchar(20), `status` varchar(30), `closed_date` date

Foreign keys: customer_id → customer_accounts; audit_id → audits

### `calibration_records`
`site_id` bigint, `instrument` varchar(150), `kind` varchar(30), `last_date` date, `due_date` date, `result_value` decimal(14,2), `status` varchar(30)

Foreign keys: site_id → sites

### `spc_measurements`
`customer_id` bigint, `project_id` bigint, `characteristic` varchar(120), `subgroup_no` int, `measured_value` decimal(14,4), `usl` decimal(14,4), `lsl` decimal(14,4), `measured_at` datetime

Foreign keys: customer_id → customer_accounts; project_id → projects

### `purchase_orders`
`customer_id` bigint, `po_number` varchar(40), `supplier_id` bigint, `project_id` bigint, `part_number` varchar(60), `qty` int, `unit_price` decimal(14,2), `status` varchar(30), `order_date` date, `promised_date` date, `received_date` date, `incoming_inspection` varchar(30), `lead_time_days` int

Foreign keys: customer_id → customer_accounts; supplier_id → suppliers; project_id → projects

### `inventory_items`
`customer_id` bigint, `part_number` varchar(60), `description` varchar(200), `site_id` bigint, `bin_location` varchar(40), `lot_number` varchar(60), `on_hand` int, `allocated` int, `consignment_qty` int, `min_qty` int, `max_qty` int, `lifecycle` varchar(30), `alternate_part` varchar(60), `last_time_buy_qty` int, `redesign_status` varchar(100)

Foreign keys: customer_id → customer_accounts; site_id → sites

### `shipments`
`customer_id` bigint, `shipment_no` varchar(40), `project_id` bigint, `direction` varchar(20), `carrier` varchar(80), `tracking_no` varchar(80), `origin` varchar(120), `destination` varchar(120), `status` varchar(30), `customs_status` varchar(30), `eta` date, `shipped_date` date, `delivered_date` date, `exception_note` varchar(300)

Foreign keys: customer_id → customer_accounts; project_id → projects

### `shipment_events`
`customer_id` bigint, `shipment_id` bigint, `event_name` varchar(150), `location` varchar(120), `event_time` datetime

Foreign keys: customer_id → customer_accounts; shipment_id → shipments

### `forecasts`
`customer_id` bigint, `project_id` bigint, `part_number` varchar(60), `forecast_period` varchar(20), `forecast_qty` int, `mrp_qty` int, `committed_qty` int, `actual_qty` int, `status` varchar(30), `uploaded_by` varchar(120)

Foreign keys: customer_id → customer_accounts; project_id → projects

### `rmas`
`customer_id` bigint, `rma_number` varchar(40), `serial_number` varchar(80), `product` varchar(150), `reason_code` varchar(40), `description` text, `status` varchar(30), `inbound_tracking` varchar(80), `outbound_tracking` varchar(80), `label_code` varchar(60), `triage_route` varchar(80), `warranty_status` varchar(30), `requested_date` date

Foreign keys: customer_id → customer_accounts

### `repair_cases`
`customer_id` bigint, `rma_id` bigint, `diagnostics` text, `quote_amount` decimal(14,2), `quote_status` varchar(30), `repair_actions` text, `final_test_result` varchar(60), `status` varchar(30), `outbound_tracking` varchar(80)

Foreign keys: customer_id → customer_accounts; rma_id → rmas

### `warranty_claims`
`customer_id` bigint, `claim_number` varchar(40), `rma_id` bigint, `product` varchar(150), `failure_mode` varchar(120), `coverage` varchar(30), `status` varchar(30), `amount` decimal(14,2), `approver` varchar(120)

Foreign keys: customer_id → customer_accounts; rma_id → rmas

### `spare_parts`
`part_number` varchar(60), `name` varchar(150), `cross_reference` varchar(120), `stock_qty` int, `price` decimal(14,2), `lifecycle` varchar(30)

### `spare_part_orders`
`customer_id` bigint, `order_number` varchar(40), `spare_part_id` bigint, `qty` int, `status` varchar(30), `tracking_no` varchar(80), `ordered_date` date

Foreign keys: customer_id → customer_accounts; spare_part_id → spare_parts

### `eol_notices`
`customer_id` bigint, `part_number` varchar(60), `title` varchar(200), `notice_date` date, `last_time_buy_date` date, `ltb_qty` int, `storage_plan` varchar(300), `consignment_qty` int, `migration_plan` text, `status` varchar(30)

Foreign keys: customer_id → customer_accounts

### `notifications`
`customer_id` bigint, `user_id` bigint, `kind` varchar(40), `title` varchar(200), `message` text, `link` varchar(200), `read_flag` tinyint(1)

Foreign keys: customer_id → customer_accounts; user_id → users

### `approvals`
`customer_id` bigint, `entity_type` varchar(60), `entity_id` bigint, `title` varchar(200), `requested_by` varchar(120), `approver_role` varchar(40), `status` varchar(30), `decision_note` varchar(300), `decided_by` varchar(120), `decided_at` datetime

Foreign keys: customer_id → customer_accounts

### `comm_threads`
`customer_id` bigint, `project_id` bigint, `subject` varchar(200), `created_by` varchar(120), `status` varchar(30)

Foreign keys: customer_id → customer_accounts; project_id → projects

### `comm_messages`
`customer_id` bigint, `thread_id` bigint, `author` varchar(120), `body` text

Foreign keys: customer_id → customer_accounts; thread_id → comm_threads

### `attachments`
`customer_id` bigint, `owner_type` varchar(60), `owner_id` bigint, `file_name` varchar(255), `stored_name` varchar(255), `content_type` varchar(120), `size_bytes` bigint, `uploaded_by` varchar(120)

Foreign keys: customer_id → customer_accounts

### `knowledge_articles`
`customer_id` bigint, `category` varchar(40), `title` varchar(200), `body` text, `tags` varchar(200), `audience` varchar(20)

Foreign keys: customer_id → customer_accounts

### `saved_views`
`user_id` bigint, `name` varchar(120), `scope_name` varchar(60), `filters_json` text

Foreign keys: user_id → users

### `saved_reports`
`user_id` bigint, `name` varchar(150), `resource` varchar(60), `filters_json` text, `schedule_type` varchar(20), `share_token` varchar(80)

Foreign keys: user_id → users
