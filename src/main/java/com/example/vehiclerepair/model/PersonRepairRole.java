package com.example.vehiclerepair.model;

public enum PersonRepairRole {
    /** Registers vehicles that need repair. */
    VEHICLE_INTAKE,
    /** Marks work as finished (repair completed). */
    REPAIR_COMPLETION_REPORTER,
    /** Signs off after review. */
    REPAIR_ACCEPTOR,
    ADMIN
}
