package com.example.vehiclerepair.model;

import jakarta.persistence.*;

@Entity
@Table(name = "vr_persons")
public class Person {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "first_name", nullable = false)
    private String firstName;

    @Column(name = "last_name", nullable = false)
    private String lastName;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(name = "password_hash")
    private String passwordHash;

    @Enumerated(EnumType.STRING)
    @Column(name = "repair_role", nullable = false, length = 64)
    private PersonRepairRole repairRole = PersonRepairRole.VEHICLE_INTAKE;

    public Person() {}

    public Person(String firstName, String lastName, String email, PersonRepairRole repairRole) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.repairRole = repairRole;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public PersonRepairRole getRepairRole() {
        return repairRole;
    }

    public void setRepairRole(PersonRepairRole repairRole) {
        this.repairRole = repairRole;
    }

    public String getFullName() {
        return firstName + " " + lastName;
    }
}
