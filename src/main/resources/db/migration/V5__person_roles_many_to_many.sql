-- Allow multiple repair roles per person (was one row per person via PK on person_id).

CREATE TABLE vr_person_roles_new (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    person_id BIGINT NOT NULL,
    role_id BIGINT NOT NULL,
    CONSTRAINT uq_vpr_person_role UNIQUE (person_id, role_id),
    CONSTRAINT fk_vpr_new_person FOREIGN KEY (person_id) REFERENCES vr_persons (id) ON DELETE CASCADE,
    CONSTRAINT fk_vpr_new_role FOREIGN KEY (role_id) REFERENCES vr_repair_roles (id)
);

INSERT INTO vr_person_roles_new (person_id, role_id)
SELECT person_id, role_id FROM vr_person_roles;

DROP TABLE vr_person_roles;

RENAME TABLE vr_person_roles_new TO vr_person_roles;
