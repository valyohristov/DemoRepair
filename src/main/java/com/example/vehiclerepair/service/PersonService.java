package com.example.vehiclerepair.service;

import com.example.vehiclerepair.model.Person;
import com.example.vehiclerepair.model.PersonRepairRole;
import com.example.vehiclerepair.repository.PersonRepository;
import jakarta.transaction.Transactional;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class PersonService {

    private final PersonRepository personRepository;
    private final PasswordEncoder passwordEncoder;

    public PersonService(PersonRepository personRepository, PasswordEncoder passwordEncoder) {
        this.personRepository = personRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public List<Person> findAllOrdered() {
        return personRepository.findAll().stream().sorted((a, b) -> Long.compare(a.getId(), b.getId())).toList();
    }

    public Optional<Person> findById(Long id) {
        return personRepository.findById(id);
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
        person.setRepairRole(role);
        return personRepository.save(person);
    }

    @Transactional
    public void updateExisting(Person person, String newPasswordPlain, PersonRepairRole role) {
        Person existing = personRepository.findById(person.getId()).orElseThrow();
        existing.setFirstName(person.getFirstName());
        existing.setLastName(person.getLastName());
        existing.setEmail(person.getEmail().trim());
        existing.setRepairRole(role);
        if (newPasswordPlain != null && !newPasswordPlain.isBlank()) {
            existing.setPasswordHash(passwordEncoder.encode(newPasswordPlain));
        }
        personRepository.save(existing);
    }

    @Transactional
    public void delete(Long id) {
        personRepository.deleteById(id);
    }
}
