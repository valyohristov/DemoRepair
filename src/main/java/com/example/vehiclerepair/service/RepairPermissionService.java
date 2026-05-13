package com.example.vehiclerepair.service;

import com.example.vehiclerepair.model.Person;
import com.example.vehiclerepair.model.PersonRepairRole;
import com.example.vehiclerepair.model.RepairTicket;
import com.example.vehiclerepair.model.RepairTicketStatus;
import com.example.vehiclerepair.web.UiPermissions;
import org.springframework.stereotype.Service;

@Service
public class RepairPermissionService {

    public UiPermissions uiPermissionsFor(Person person) {
        return UiPermissions.fromPerson(person);
    }

    public boolean canManagePersons(Person person) {
        return person.getRepairRole() == PersonRepairRole.ADMIN;
    }

    public boolean canRegisterVehicleRepair(Person person) {
        return person.getRepairRole() == PersonRepairRole.VEHICLE_INTAKE || person.getRepairRole() == PersonRepairRole.ADMIN;
    }

    public boolean canViewTicketDetail(Person person, RepairTicket ticket) {
        return switch (person.getRepairRole()) {
            case ADMIN -> true;
            case VEHICLE_INTAKE -> ticket.getSubmittedBy().getId().equals(person.getId());
            case REPAIR_COMPLETION_REPORTER -> ticket.getStatus() == RepairTicketStatus.SUBMITTED;
            case REPAIR_ACCEPTOR -> ticket.getStatus() == RepairTicketStatus.AWAITING_ACCEPTANCE
                    && ticket.getCompletionReportedAt() != null;
        };
    }

    public boolean canReportCompletion(Person person, RepairTicket ticket) {
        if (ticket.getStatus() != RepairTicketStatus.SUBMITTED) {
            return false;
        }
        return person.getRepairRole() == PersonRepairRole.REPAIR_COMPLETION_REPORTER
               || person.getRepairRole() == PersonRepairRole.ADMIN;
    }

    public boolean canAcceptRepair(Person person, RepairTicket ticket) {
        if (ticket.getStatus() != RepairTicketStatus.AWAITING_ACCEPTANCE || ticket.getCompletionReportedAt() == null) {
            return false;
        }
        return person.getRepairRole() == PersonRepairRole.REPAIR_ACCEPTOR
               || person.getRepairRole() == PersonRepairRole.ADMIN;
    }

    public boolean canDeclineRepair(Person person, RepairTicket ticket) {
        if (ticket.getStatus() != RepairTicketStatus.AWAITING_ACCEPTANCE || ticket.getCompletionReportedAt() == null) {
            return false;
        }
        return person.getRepairRole() == PersonRepairRole.REPAIR_ACCEPTOR
               || person.getRepairRole() == PersonRepairRole.ADMIN;
    }
}
