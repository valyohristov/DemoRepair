package com.example.vehiclerepair.repository;

import com.example.vehiclerepair.model.RepairRoleDefinition;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RepairRoleDefinitionRepository extends JpaRepository<RepairRoleDefinition, Long> {

    Optional<RepairRoleDefinition> findByCode(String code);
}
