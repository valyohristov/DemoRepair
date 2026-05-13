ALTER TABLE vr_repair_tickets
    ADD COLUMN decline_note VARCHAR(2000) NULL,
    ADD COLUMN declined_at DATETIME(6) NULL,
    ADD COLUMN declined_by_id BIGINT NULL;

ALTER TABLE vr_repair_tickets
    ADD CONSTRAINT fk_vr_ticket_declined_by FOREIGN KEY (declined_by_id) REFERENCES vr_persons (id);
