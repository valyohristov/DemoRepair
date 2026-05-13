-- Password for every account below is: password (BCrypt strength 10, same helper hash as DemoTarget demo)
INSERT INTO vr_persons (first_name, last_name, email, password_hash, repair_role) VALUES
('Alice', 'Registrar', 'alice.registrar@example.com', '$2a$10$7Xld6l7sMsTGWw8N8EuFYuuwLc1hHCkD7vxTfHBG2ejVEwHaukP3G', 'VEHICLE_INTAKE'),
('Bob', 'Mechanic', 'bob.mechanic@example.com', '$2a$10$7Xld6l7sMsTGWw8N8EuFYuuwLc1hHCkD7vxTfHBG2ejVEwHaukP3G', 'REPAIR_COMPLETION_REPORTER'),
('Carol', 'Approver', 'carol.approver@example.com', '$2a$10$7Xld6l7sMsTGWw8N8EuFYuuwLc1hHCkD7vxTfHBG2ejVEwHaukP3G', 'REPAIR_ACCEPTOR'),
('Super', 'Admin', 'admin@example.com', '$2a$10$7Xld6l7sMsTGWw8N8EuFYuuwLc1hHCkD7vxTfHBG2ejVEwHaukP3G', 'ADMIN');

INSERT INTO vr_repair_tickets (vehicle_identifier, problem_description, status, submitted_by_id)
VALUES ('VH-7788', 'Engine warning light after cold start.', 'SUBMITTED', 1);
