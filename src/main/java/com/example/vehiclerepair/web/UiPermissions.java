package com.example.vehiclerepair.web;

import com.example.vehiclerepair.model.Person;
import com.example.vehiclerepair.model.PersonRepairRole;

/** Nav + coarse UI flags derived from repair role (see {@link com.example.vehiclerepair.service.RepairPermissionService}). */
public final class UiPermissions {

    private final boolean registerVehicleForRepair;
    private final boolean managePersons;

    /** True when the reporter role should see SUBMITTED work queue hints. */
    private final boolean repairReporterRole;

    /** True when acceptor sees AWAITING queue. */
    private final boolean repairAcceptorRole;

    private final boolean administrator;

    private UiPermissions(boolean registerVehicleForRepair,
                          boolean managePersons,
                          boolean repairReporterRole,
                          boolean repairAcceptorRole,
                          boolean administrator) {
        this.registerVehicleForRepair = registerVehicleForRepair;
        this.managePersons = managePersons;
        this.repairReporterRole = repairReporterRole;
        this.repairAcceptorRole = repairAcceptorRole;
        this.administrator = administrator;
    }

    public static UiPermissions fromPerson(Person p) {
        return switch (p.getRepairRole()) {
            case VEHICLE_INTAKE -> new UiPermissions(true, false, false, false, false);
            case REPAIR_COMPLETION_REPORTER -> new UiPermissions(false, false, true, false, false);
            case REPAIR_ACCEPTOR -> new UiPermissions(false, false, false, true, false);
            case ADMIN -> new UiPermissions(true, true, true, true, true);
        };
    }

    public static UiPermissions anonymous() {
        return new UiPermissions(false, false, false, false, false);
    }

    public boolean getRegisterVehicleForRepair() {
        return registerVehicleForRepair;
    }

    public boolean getManagePersons() {
        return managePersons;
    }

    public boolean getRepairReporterRole() {
        return repairReporterRole;
    }

    public boolean getRepairAcceptorRole() {
        return repairAcceptorRole;
    }

    public boolean getAdministrator() {
        return administrator;
    }
}
