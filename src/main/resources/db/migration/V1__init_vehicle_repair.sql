CREATE TABLE vr_persons (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    first_name VARCHAR(255) NOT NULL,
    last_name VARCHAR(255) NOT NULL,
    email VARCHAR(255) NOT NULL,
    password_hash VARCHAR(255) NULL,
    repair_role VARCHAR(64) NOT NULL,
    CONSTRAINT uq_vr_person_email UNIQUE (email)
);

CREATE TABLE vr_repair_tickets (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    vehicle_identifier VARCHAR(255) NOT NULL,
    problem_description VARCHAR(2000) NOT NULL,
    status VARCHAR(32) NOT NULL,
    submitted_by_id BIGINT NOT NULL,
    completion_note VARCHAR(2000) NULL,
    completion_reported_at DATETIME(6) NULL,
    completion_reported_by_id BIGINT NULL,
    acceptance_note VARCHAR(2000) NULL,
    accepted_at DATETIME(6) NULL,
    accepted_by_id BIGINT NULL,
    CONSTRAINT fk_vr_ticket_submitter FOREIGN KEY (submitted_by_id) REFERENCES vr_persons (id),
    CONSTRAINT fk_vr_ticket_completer FOREIGN KEY (completion_reported_by_id) REFERENCES vr_persons (id),
    CONSTRAINT fk_vr_ticket_acceptor FOREIGN KEY (accepted_by_id) REFERENCES vr_persons (id)
);

CREATE INDEX idx_vr_ticket_status ON vr_repair_tickets (status);
CREATE INDEX idx_vr_ticket_submitter ON vr_repair_tickets (submitted_by_id);
