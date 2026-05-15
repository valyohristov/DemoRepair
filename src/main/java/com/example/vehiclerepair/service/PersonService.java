package com.example.vehiclerepair.service;

import com.example.vehiclerepair.model.Person;
import com.example.vehiclerepair.model.PersonRepairRole;
import com.example.vehiclerepair.model.PersonRoleAssignment;
import com.example.vehiclerepair.model.RepairRoleDefinition;
import com.example.vehiclerepair.repository.PersonRepository;
import com.example.vehiclerepair.repository.RepairRoleDefinitionRepository;
import jakarta.transaction.Transactional;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Service
public class PersonService {

    private final PersonRepository personRepository;
    private final RepairRoleDefinitionRepository repairRoleDefinitionRepository;
    private final PasswordEncoder passwordEncoder;

    public PersonService(PersonRepository personRepository,
                         RepairRoleDefinitionRepository repairRoleDefinitionRepository,
                         PasswordEncoder passwordEncoder) {
        this.personRepository = personRepository;
        this.repairRoleDefinitionRepository = repairRoleDefinitionRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public List<Person> findAllOrdered() {
        return personRepository.findAllOrderByIdWithRole();
    }

    public Optional<Person> findById(Long id) {
        return personRepository.findByIdWithRole(id);
    }

    @Transactional
    public Person saveNew(Person person, String plainPassword, Set<PersonRepairRole> roles) {
        if (roles == null || roles.isEmpty()) {
            throw new IllegalArgumentException("Select at least one repair role");
        }
        if (person.getEmail() == null || person.getEmail().isBlank()) {
            throw new IllegalArgumentException("Email is required");
        }
        if (plainPassword == null || plainPassword.isBlank()) {
            throw new IllegalArgumentException("Password is required");
        }
        person.setPasswordHash(passwordEncoder.encode(plainPassword));
        person.getRoleAssignments().clear();
        Person saved = personRepository.save(person);

        applyRoles(saved, roles);
        return personRepository.save(saved);
    }

    @Transactional
    public void updateExisting(Person person, String newPasswordPlain, Set<PersonRepairRole> roles) {
        if (roles == null || roles.isEmpty()) {
            throw new IllegalArgumentException("Select at least one repair role");
        }
        Person existing = personRepository.findByIdWithRole(person.getId()).orElseThrow();
        existing.setFirstName(person.getFirstName());
        existing.setLastName(person.getLastName());
        existing.setEmail(person.getEmail().trim());
        if (newPasswordPlain != null && !newPasswordPlain.isBlank()) {
            existing.setPasswordHash(passwordEncoder.encode(newPasswordPlain));
        }

        existing.getRoleAssignments().clear();
        // Flush so DELETEs on vr_person_roles run before we INSERT replacements (unique person_id + role_id).
        personRepository.flush();
        applyRoles(existing, roles);
        personRepository.save(existing);
    }

    private void applyRoles(Person person, Set<PersonRepairRole> roles) {
        for (PersonRepairRole code : new LinkedHashSet<>(roles)) {
            RepairRoleDefinition def = repairRoleDefinitionRepository.findByCode(code.name())
                    .orElseThrow(() -> new IllegalArgumentException("Unknown role: " + code.name()));
            PersonRoleAssignment assignment = new PersonRoleAssignment();
            assignment.setPerson(person);
            assignment.setRole(def);
            person.getRoleAssignments().add(assignment);
        }
    }

    @Transactional
    public void delete(Long id) {
        personRepository.deleteById(id);
    }
}
