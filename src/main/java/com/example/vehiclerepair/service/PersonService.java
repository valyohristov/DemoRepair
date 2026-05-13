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

import java.util.List;
import java.util.Optional;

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
    public Person saveNew(Person person, String plainPassword, PersonRepairRole role) {
        if (person.getEmail() == null || person.getEmail().isBlank()) {
            throw new IllegalArgumentException("Email is required");
        }
        if (plainPassword == null || plainPassword.isBlank()) {
            throw new IllegalArgumentException("Password is required");
        }
        person.setPasswordHash(passwordEncoder.encode(plainPassword));
        person.setRoleAssignment(null);
        Person saved = personRepository.save(person);

        RepairRoleDefinition def = repairRoleDefinitionRepository.findByCode(role.name())
                .orElseThrow(() -> new IllegalArgumentException("Unknown role: " + role.name()));
        PersonRoleAssignment assignment = new PersonRoleAssignment();
        assignment.setPerson(saved);
        assignment.setRole(def);
        saved.setRoleAssignment(assignment);
        return personRepository.save(saved);
    }

    @Transactional
    public void updateExisting(Person person, String newPasswordPlain, PersonRepairRole role) {
        Person existing = personRepository.findByIdWithRole(person.getId()).orElseThrow();
        existing.setFirstName(person.getFirstName());
        existing.setLastName(person.getLastName());
        existing.setEmail(person.getEmail().trim());
        if (newPasswordPlain != null && !newPasswordPlain.isBlank()) {
            existing.setPasswordHash(passwordEncoder.encode(newPasswordPlain));
        }

        RepairRoleDefinition def = repairRoleDefinitionRepository.findByCode(role.name())
                .orElseThrow(() -> new IllegalArgumentException("Unknown role: " + role.name()));
        PersonRoleAssignment ra = existing.getRoleAssignment();
        if (ra == null) {
            ra = new PersonRoleAssignment();
            ra.setPerson(existing);
            existing.setRoleAssignment(ra);
        }
        ra.setRole(def);
        personRepository.save(existing);
    }

    @Transactional
    public void delete(Long id) {
        personRepository.deleteById(id);
    }
}
