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
        return person.hasRepairRole(PersonRepairRole.ADMIN);
    }

    public boolean canRegisterVehicleRepair(Person person) {
        return person.hasRepairRole(PersonRepairRole.VEHICLE_INTAKE)
               || person.hasRepairRole(PersonRepairRole.ADMIN);
    }

    public boolean canViewTicketDetail(Person person, RepairTicket ticket) {
        if (person.hasRepairRole(PersonRepairRole.ADMIN)) {
            return true;
        }
        if (person.hasRepairRole(PersonRepairRole.VEHICLE_INTAKE)
                && ticket.getSubmittedBy().getId().equals(person.getId())) {
            return true;
        }
        if (person.hasRepairRole(PersonRepairRole.REPAIR_COMPLETION_REPORTER)
                && ticket.getStatus() == RepairTicketStatus.SUBMITTED) {
            return true;
        }
        return person.hasRepairRole(PersonRepairRole.REPAIR_ACCEPTOR)
                && ticket.getStatus() == RepairTicketStatus.AWAITING_ACCEPTANCE
                && ticket.getCompletionReportedAt() != null;
    }

    public boolean canReportCompletion(Person person, RepairTicket ticket) {
        if (ticket.getStatus() != RepairTicketStatus.SUBMITTED) {
            return false;
        }
        return person.hasRepairRole(PersonRepairRole.REPAIR_COMPLETION_REPORTER)
               || person.hasRepairRole(PersonRepairRole.ADMIN);
    }

    public boolean canAcceptRepair(Person person, RepairTicket ticket) {
        if (ticket.getStatus() != RepairTicketStatus.AWAITING_ACCEPTANCE || ticket.getCompletionReportedAt() == null) {
            return false;
        }
        return person.hasRepairRole(PersonRepairRole.REPAIR_ACCEPTOR)
               || person.hasRepairRole(PersonRepairRole.ADMIN);
    }

    public boolean canDeclineRepair(Person person, RepairTicket ticket) {
        if (ticket.getStatus() != RepairTicketStatus.AWAITING_ACCEPTANCE || ticket.getCompletionReportedAt() == null) {
            return false;
        }
        return person.hasRepairRole(PersonRepairRole.REPAIR_ACCEPTOR)
               || person.hasRepairRole(PersonRepairRole.ADMIN);
    }
}
