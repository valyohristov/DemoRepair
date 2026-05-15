package com.example.vehiclerepair.service;

import com.example.vehiclerepair.model.Person;
import com.example.vehiclerepair.model.PersonRepairRole;
import com.example.vehiclerepair.model.RepairTicket;
import com.example.vehiclerepair.model.RepairTicketStatus;
import com.example.vehiclerepair.repository.RepairTicketRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class RepairTicketService {

    private final RepairTicketRepository repairTicketRepository;
    private final RepairPermissionService repairPermissionService;

    public RepairTicketService(RepairTicketRepository repairTicketRepository,
                               RepairPermissionService repairPermissionService) {
        this.repairTicketRepository = repairTicketRepository;
        this.repairPermissionService = repairPermissionService;
    }

    public List<RepairTicket> listVisibleTickets(Person viewer) {
        if (viewer.hasRepairRole(PersonRepairRole.ADMIN)) {
            return repairTicketRepository.findAllByOrderByIdDesc();
        }
        Map<Long, RepairTicket> merged = new LinkedHashMap<>();
        if (viewer.hasRepairRole(PersonRepairRole.VEHICLE_INTAKE)) {
            for (RepairTicket t : repairTicketRepository.findBySubmittedBy_IdOrderByIdDesc(viewer.getId())) {
                merged.put(t.getId(), t);
            }
        }
        if (viewer.hasRepairRole(PersonRepairRole.REPAIR_COMPLETION_REPORTER)) {
            for (RepairTicket t : repairTicketRepository.findByStatusOrderByIdDesc(RepairTicketStatus.SUBMITTED)) {
                merged.put(t.getId(), t);
            }
        }
        if (viewer.hasRepairRole(PersonRepairRole.REPAIR_ACCEPTOR)) {
            for (RepairTicket t : repairTicketRepository.findByStatusAndCompletionReportedAtIsNotNullOrderByIdDesc(
                    RepairTicketStatus.AWAITING_ACCEPTANCE)) {
                merged.put(t.getId(), t);
            }
        }
        return merged.values().stream()
                .sorted(Comparator.comparing(RepairTicket::getId).reversed())
                .toList();
    }

    public Optional<RepairTicket> getByIdForViewer(Long id, Person viewer) {
        return repairTicketRepository.findById(id).filter(t -> repairPermissionService.canViewTicketDetail(viewer, t));
    }

    @Transactional
    public RepairTicket create(Person intakePerson, String vehicleIdentifier, String problemDescription) {
        if (!repairPermissionService.canRegisterVehicleRepair(intakePerson)) {
            throw new IllegalStateException("Not allowed to register vehicles for repair");
        }
        if (vehicleIdentifier == null || vehicleIdentifier.isBlank()) {
            throw new IllegalArgumentException("Vehicle identifier is required");
        }
        if (problemDescription == null || problemDescription.isBlank()) {
            throw new IllegalArgumentException("Problem description is required");
        }
        RepairTicket t = new RepairTicket(vehicleIdentifier.trim(), problemDescription.trim(), intakePerson);
        return repairTicketRepository.save(t);
    }

    @Transactional
    public void reportCompletion(Person reporter, Long ticketId, String completionNote) {
        RepairTicket t = repairTicketRepository.findById(ticketId)
                .orElseThrow(() -> new IllegalArgumentException("Unknown ticket"));
        if (!repairPermissionService.canReportCompletion(reporter, t)) {
            throw new IllegalStateException("Not allowed to report completion");
        }
        if (completionNote != null && completionNote.length() > 2000) {
            throw new IllegalArgumentException("Completion note is too long");
        }
        t.setDeclineNote(null);
        t.setDeclinedAt(null);
        t.setDeclinedBy(null);
        t.setCompletionNote(completionNote != null ? completionNote.trim() : "");
        t.setCompletionReportedAt(Instant.now());
        t.setCompletionReportedBy(reporter);
        t.setStatus(RepairTicketStatus.AWAITING_ACCEPTANCE);
        repairTicketRepository.save(t);
    }

    @Transactional
    public void accept(Person acceptor, Long ticketId, String acceptanceNote) {
        RepairTicket t = repairTicketRepository.findById(ticketId)
                .orElseThrow(() -> new IllegalArgumentException("Unknown ticket"));
        if (!repairPermissionService.canAcceptRepair(acceptor, t)) {
            throw new IllegalStateException("Not allowed to accept this repair");
        }
        if (acceptanceNote != null && acceptanceNote.length() > 2000) {
            throw new IllegalArgumentException("Acceptance note is too long");
        }
        t.setAcceptanceNote(acceptanceNote != null ? acceptanceNote.trim() : "");
        t.setAcceptedAt(Instant.now());
        t.setAcceptedBy(acceptor);
        t.setStatus(RepairTicketStatus.ACCEPTED);
        repairTicketRepository.save(t);
    }

    @Transactional
    public void declineRepair(Person acceptor, Long ticketId, String declineNote) {
        RepairTicket t = repairTicketRepository.findById(ticketId)
                .orElseThrow(() -> new IllegalArgumentException("Unknown ticket"));
        if (!repairPermissionService.canDeclineRepair(acceptor, t)) {
            throw new IllegalStateException("Not allowed to decline this repair");
        }
        if (declineNote == null || declineNote.isBlank()) {
            throw new IllegalArgumentException("A short reason is required when sending the repair back.");
        }
        if (declineNote.length() > 2000) {
            throw new IllegalArgumentException("Decline note is too long");
        }
        t.setDeclineNote(declineNote.trim());
        t.setDeclinedAt(Instant.now());
        t.setDeclinedBy(acceptor);
        t.setStatus(RepairTicketStatus.SUBMITTED);
        t.setCompletionNote(null);
        t.setCompletionReportedAt(null);
        t.setCompletionReportedBy(null);
        repairTicketRepository.save(t);
    }
}
