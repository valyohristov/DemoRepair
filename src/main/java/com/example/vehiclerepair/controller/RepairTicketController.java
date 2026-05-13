package com.example.vehiclerepair.controller;

import com.example.vehiclerepair.model.Person;
import com.example.vehiclerepair.model.RepairTicket;
import com.example.vehiclerepair.security.CurrentPersonService;
import com.example.vehiclerepair.service.RepairPermissionService;
import com.example.vehiclerepair.service.RepairTicketService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/tickets")
public class RepairTicketController {

    private final RepairTicketService repairTicketService;
    private final CurrentPersonService currentPersonService;
    private final RepairPermissionService repairPermissionService;

    public RepairTicketController(RepairTicketService repairTicketService,
                                  CurrentPersonService currentPersonService,
                                  RepairPermissionService repairPermissionService) {
        this.repairTicketService = repairTicketService;
        this.currentPersonService = currentPersonService;
        this.repairPermissionService = repairPermissionService;
    }

    @GetMapping
    public String list(Model model) {
        Person me = currentPersonService.requireCurrentPerson();
        model.addAttribute("tickets", repairTicketService.listVisibleTickets(me));
        model.addAttribute("roleLabel", me.getRepairRole().name());
        return "tickets/index";
    }

    @GetMapping("/register")
    public String showRegisterForm(Model model) {
        Person me = currentPersonService.requireCurrentPerson();
        if (!repairPermissionService.canRegisterVehicleRepair(me)) {
            model.addAttribute("message", "Only vehicle intake registrars can open this screen.");
            return "no-access";
        }
        model.addAttribute("vehicleIdentifier", "");
        model.addAttribute("problemDescription", "");
        return "tickets/register";
    }

    @PostMapping("/register")
    public String register(RedirectAttributes redirectAttributes,
                           @RequestParam String vehicleIdentifier,
                           @RequestParam String problemDescription) {
        Person me = currentPersonService.requireCurrentPerson();
        try {
            RepairTicket saved = repairTicketService.create(me, vehicleIdentifier, problemDescription);
            redirectAttributes.addFlashAttribute("successMsg", "Ticket #" + saved.getId() + " created.");
            return "redirect:/tickets/" + saved.getId();
        } catch (RuntimeException ex) {
            redirectAttributes.addFlashAttribute("errorMsg", ex.getMessage());
            return "redirect:/tickets/register";
        }
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model) {
        Person me = currentPersonService.requireCurrentPerson();
        var ticket = repairTicketService.getByIdForViewer(id, me);
        if (ticket.isEmpty()) {
            return "redirect:/tickets";
        }
        RepairTicket t = ticket.get();
        model.addAttribute("ticket", t);
        model.addAttribute("canReportCompletion", repairPermissionService.canReportCompletion(me, t));
        model.addAttribute("canAccept", repairPermissionService.canAcceptRepair(me, t));
        model.addAttribute("canDecline", repairPermissionService.canDeclineRepair(me, t));
        return "tickets/detail";
    }

    @PostMapping("/{id}/report-completion")
    public String reportCompletion(RedirectAttributes redirectAttributes,
                                 @PathVariable Long id,
                                 @RequestParam(value = "completionNote", required = false) String completionNote) {
        Person me = currentPersonService.requireCurrentPerson();
        try {
            repairTicketService.reportCompletion(me, id, completionNote != null ? completionNote : "");
            redirectAttributes.addFlashAttribute("successMsg", "Marked as completed pending acceptance.");
        } catch (RuntimeException ex) {
            redirectAttributes.addFlashAttribute("errorMsg", ex.getMessage());
        }
        return "redirect:/tickets/" + id;
    }

    @PostMapping("/{id}/accept")
    public String accept(RedirectAttributes redirectAttributes,
                         @PathVariable Long id,
                         @RequestParam(value = "acceptanceNote", required = false) String acceptanceNote) {
        Person me = currentPersonService.requireCurrentPerson();
        try {
            repairTicketService.accept(me, id, acceptanceNote != null ? acceptanceNote : "");
            redirectAttributes.addFlashAttribute("successMsg", "Repair accepted.");
        } catch (RuntimeException ex) {
            redirectAttributes.addFlashAttribute("errorMsg", ex.getMessage());
        }
        return "redirect:/tickets/" + id;
    }

    @PostMapping("/{id}/decline")
    public String postDecline(RedirectAttributes redirectAttributes,
                              @PathVariable Long id,
                              @RequestParam("declineNote") String declineNote) {
        Person me = currentPersonService.requireCurrentPerson();
        try {
            repairTicketService.declineRepair(me, id, declineNote != null ? declineNote : "");
            redirectAttributes.addFlashAttribute("successMsg", "Returned to repair for rework.");
        } catch (RuntimeException ex) {
            redirectAttributes.addFlashAttribute("errorMsg", ex.getMessage());
        }
        return "redirect:/tickets/" + id;
    }
}
