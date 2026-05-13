package com.example.vehiclerepair.config;

import com.example.vehiclerepair.security.CurrentPersonService;
import com.example.vehiclerepair.service.RepairPermissionService;
import com.example.vehiclerepair.web.UiPermissions;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice
public class UiPermissionsAdvice {

    private final CurrentPersonService currentPersonService;
    private final RepairPermissionService repairPermissionService;

    public UiPermissionsAdvice(CurrentPersonService currentPersonService,
                               RepairPermissionService repairPermissionService) {
        this.currentPersonService = currentPersonService;
        this.repairPermissionService = repairPermissionService;
    }

    @ModelAttribute("perm")
    public UiPermissions uiPermissions() {
        return currentPersonService.getCurrentPerson().map(repairPermissionService::uiPermissionsFor).orElseGet(
                UiPermissions::anonymous);
    }
}
