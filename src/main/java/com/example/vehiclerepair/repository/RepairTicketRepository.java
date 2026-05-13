package com.example.vehiclerepair.repository;

import com.example.vehiclerepair.model.RepairTicket;
import com.example.vehiclerepair.model.RepairTicketStatus;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RepairTicketRepository extends JpaRepository<RepairTicket, Long> {

    @EntityGraph(attributePaths = {"submittedBy", "completionReportedBy", "acceptedBy", "declinedBy"})
    List<RepairTicket> findAllByOrderByIdDesc();

    @EntityGraph(attributePaths = {"submittedBy", "completionReportedBy", "acceptedBy", "declinedBy"})
    List<RepairTicket> findBySubmittedBy_IdOrderByIdDesc(Long submittedById);

    @EntityGraph(attributePaths = {"submittedBy", "completionReportedBy", "acceptedBy", "declinedBy"})
    List<RepairTicket> findByStatusOrderByIdDesc(RepairTicketStatus status);

    /** Acceptors only care about tickets that actually have a completion report on file. */
    @EntityGraph(attributePaths = {"submittedBy", "completionReportedBy", "acceptedBy", "declinedBy"})
    List<RepairTicket> findByStatusAndCompletionReportedAtIsNotNullOrderByIdDesc(RepairTicketStatus status);
}
