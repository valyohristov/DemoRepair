package com.example.vehiclerepair.model;

import jakarta.persistence.*;

@Entity
@Table(name = "vr_person_roles")
public class PersonRoleAssignment {

    @Id
    @Column(name = "person_id")
    private Long personId;

    @OneToOne(optional = false, fetch = FetchType.LAZY)
    @MapsId
    @JoinColumn(name = "person_id")
    private Person person;

    @ManyToOne(optional = false, fetch = FetchType.EAGER)
    @JoinColumn(name = "role_id", nullable = false)
    private RepairRoleDefinition role;

    public PersonRoleAssignment() {}

    public Long getPersonId() {
        return personId;
    }

    public void setPersonId(Long personId) {
        this.personId = personId;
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
