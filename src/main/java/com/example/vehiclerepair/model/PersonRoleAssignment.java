package com.example.vehiclerepair.model;

import jakarta.persistence.*;

@Entity
@Table(
        name = "vr_person_roles",
        uniqueConstraints = @UniqueConstraint(name = "uq_vpr_person_role", columnNames = {"person_id", "role_id"})
)
public class PersonRoleAssignment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "person_id", nullable = false)
    private Person person;

    @ManyToOne(optional = false, fetch = FetchType.EAGER)
    @JoinColumn(name = "role_id", nullable = false)
    private RepairRoleDefinition role;

    public PersonRoleAssignment() {}

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Person getPerson() {
        return person;
    }

    public void setPerson(Person person) {
        this.person = person;
    }

    public RepairRoleDefinition getRole() {
        return role;
    }

    public void setRole(RepairRoleDefinition role) {
        this.role = role;
    }
}
