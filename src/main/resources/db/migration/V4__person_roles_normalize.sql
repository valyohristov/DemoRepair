-- Role catalog + per-person assignment; drops legacy column off vr_persons.

CREATE TABLE vr_repair_roles (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    code VARCHAR(64) NOT NULL,
    CONSTRAINT uq_vr_repair_roles_code UNIQUE (code)
);

INSERT INTO vr_repair_roles (code) VALUES
    ('VEHICLE_INTAKE'),
    ('REPAIR_COMPLETION_REPORTER'),
    ('REPAIR_ACCEPTOR'),
    ('ADMIN');

CREATE TABLE vr_person_roles (
    person_id BIGINT NOT NULL PRIMARY KEY,
    role_id BIGINT NOT NULL,
    CONSTRAINT fk_vpr_person FOREIGN KEY (person_id) REFERENCES vr_persons (id) ON DELETE CASCADE,
    CONSTRAINT fk_vpr_role FOREIGN KEY (role_id) REFERENCES vr_repair_roles (id)
);

INSERT INTO vr_person_roles (person_id, role_id)
SELECT p.id, r.id
FROM vr_persons p
JOIN vr_repair_roles r ON r.code = p.repair_role;

ALTER TABLE vr_persons DROP COLUMN repair_role;
