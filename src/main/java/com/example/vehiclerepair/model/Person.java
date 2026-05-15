package com.example.vehiclerepair.model;

import jakarta.persistence.*;

import java.util.*;
import java.util.stream.Collectors;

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

    @OneToMany(mappedBy = "person",
            cascade = CascadeType.ALL,
            orphanRemoval = true,
            fetch = FetchType.EAGER)
    @OrderBy("id")
    private Set<PersonRoleAssignment> roleAssignments = new LinkedHashSet<>();

    public Person() {}

    public Person(String firstName, String lastName, String email) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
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

    public Set<PersonRoleAssignment> getRoleAssignments() {
        return roleAssignments;
    }

    public void setRoleAssignments(Set<PersonRoleAssignment> roleAssignments) {
        this.roleAssignments = roleAssignments;
    }

    /** Repair roles from {@link PersonRoleAssignment} / {@link RepairRoleDefinition}. */
    public Set<PersonRepairRole> getRepairRoles() {
        if (roleAssignments == null || roleAssignments.isEmpty()) {
            return Set.of();
        }
        return roleAssignments.stream()
                .map(PersonRoleAssignment::getRole)
                .filter(Objects::nonNull)
                .map(r -> PersonRepairRole.valueOf(r.getCode()))
                .collect(Collectors.toCollection(() -> EnumSet.noneOf(PersonRepairRole.class)));
    }

    public boolean hasRepairRole(PersonRepairRole role) {
        return getRepairRoles().contains(role);
    }

    /** Comma-separated role names for list views and nav. */
    public String getRepairRolesLabel() {
        if (roleAssignments == null || roleAssignments.isEmpty()) {
            return "";
        }
        return getRepairRoles().stream()
                .sorted(Comparator.comparing(Enum::name))
                .map(Enum::name)
                .collect(Collectors.joining(", "));
    }

    public String getFullName() {
        return firstName + " " + lastName;
    }
}
