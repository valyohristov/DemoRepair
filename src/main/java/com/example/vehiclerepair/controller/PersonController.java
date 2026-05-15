package com.example.vehiclerepair.controller;

import com.example.vehiclerepair.model.Person;
import com.example.vehiclerepair.model.PersonRepairRole;
import com.example.vehiclerepair.security.CurrentPersonService;
import com.example.vehiclerepair.service.PersonService;
import com.example.vehiclerepair.service.RepairPermissionService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Controller
@RequestMapping("/persons")
public class PersonController {

    private final PersonService personService;
    private final CurrentPersonService currentPersonService;
    private final RepairPermissionService repairPermissionService;

    public PersonController(PersonService personService,
                            CurrentPersonService currentPersonService,
                            RepairPermissionService repairPermissionService) {
        this.personService = personService;
        this.currentPersonService = currentPersonService;
        this.repairPermissionService = repairPermissionService;
    }

    @GetMapping
    public String list(Model model) {
        Person me = currentPersonService.requireCurrentPerson();
        if (!repairPermissionService.canManagePersons(me)) {
            model.addAttribute("message", "Only administrators can manage persons.");
            return "no-access";
        }
        model.addAttribute("persons", personService.findAllOrdered());
        model.addAttribute("roles", PersonRepairRole.values());
        return "persons/index";
    }

    @GetMapping("/add")
    public String showAddForm(Model model) {
        Person me = currentPersonService.requireCurrentPerson();
        if (!repairPermissionService.canManagePersons(me)) {
            model.addAttribute("message", "Only administrators can manage persons.");
            return "no-access";
        }
        model.addAttribute("person", new Person());
        model.addAttribute("roles", PersonRepairRole.values());
        model.addAttribute("selectedRepairRoles", Set.of(PersonRepairRole.VEHICLE_INTAKE));
        model.addAttribute("mode", "add");
        return "persons/form";
    }

    @PostMapping("/add")
    public String add(Model model,
                      @ModelAttribute Person person,
                      @RequestParam("password") String password,
                      @RequestParam(name = "repairRoles", required = false) List<PersonRepairRole> repairRolesList) {
        Person me = currentPersonService.requireCurrentPerson();
        if (!repairPermissionService.canManagePersons(me)) {
            model.addAttribute("message", "Only administrators can manage persons.");
            return "no-access";
        }
        Set<PersonRepairRole> repairRoles = repairRolesList == null
                ? Set.of()
                : new LinkedHashSet<>(repairRolesList);
        try {
            personService.saveNew(person, password, repairRoles);
        } catch (RuntimeException ex) {
            model.addAttribute("errorMsg", ex.getMessage());
            model.addAttribute("roles", PersonRepairRole.values());
            model.addAttribute("selectedRepairRoles",
                    repairRoles.isEmpty() ? Set.of(PersonRepairRole.VEHICLE_INTAKE) : repairRoles);
            model.addAttribute("mode", "add");
            return "persons/form";
        }
        return "redirect:/persons";
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model) {
        Person me = currentPersonService.requireCurrentPerson();
        if (!repairPermissionService.canManagePersons(me)) {
            model.addAttribute("message", "Only administrators can manage persons.");
            return "no-access";
        }
        Optional<Person> person = personService.findById(id);
        if (person.isEmpty()) {
            return "redirect:/persons";
        }
        model.addAttribute("person", person.get());
        model.addAttribute("roles", PersonRepairRole.values());
        Set<PersonRepairRole> current = person.get().getRepairRoles();
        model.addAttribute("selectedRepairRoles",
                current.isEmpty() ? Set.of(PersonRepairRole.VEHICLE_INTAKE) : current);
        model.addAttribute("mode", "edit");
        return "persons/form";
    }

    @PostMapping("/edit/{id}")
    public String update(Model model,
                         @PathVariable Long id,
                         @ModelAttribute Person person,
                         @RequestParam(value = "newPassword", required = false) String newPassword,
                         @RequestParam(name = "repairRoles", required = false) List<PersonRepairRole> repairRolesList) {
        Person me = currentPersonService.requireCurrentPerson();
        if (!repairPermissionService.canManagePersons(me)) {
            model.addAttribute("message", "Only administrators can manage persons.");
            return "no-access";
        }
        person.setId(id);
        Set<PersonRepairRole> repairRoles = repairRolesList == null
                ? Set.of()
                : new LinkedHashSet<>(repairRolesList);
        try {
            personService.updateExisting(person, newPassword, repairRoles);
        } catch (RuntimeException ex) {
            model.addAttribute("errorMsg", ex.getMessage());
            model.addAttribute("roles", PersonRepairRole.values());
            model.addAttribute("selectedRepairRoles",
                    repairRoles.isEmpty() ? Set.of(PersonRepairRole.VEHICLE_INTAKE) : repairRoles);
            model.addAttribute("mode", "edit");
            return "persons/form";
        }
        return "redirect:/persons";
    }

    @GetMapping("/delete/{id}")
    public String delete(@PathVariable Long id, Model model) {
        Person me = currentPersonService.requireCurrentPerson();
        if (!repairPermissionService.canManagePersons(me)) {
            model.addAttribute("message", "Only administrators can manage persons.");
            return "no-access";
        }
        try {
            personService.delete(id);
        } catch (Exception ex) {
            model.addAttribute("message",
                    "Could not delete user (possibly still referenced by a repair ticket): " + ex.getMessage());
            return "no-access";
        }
        return "redirect:/persons";
    }
}
