package de.fhdo.bottledrop.bottledropempties.api.controller;

import de.fhdo.bottledrop.bottledropempties.application.service.BottleDropApplicationService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class BottleDropPageController {

    private final BottleDropApplicationService service;

    public BottleDropPageController(BottleDropApplicationService service) {
        this.service = service;
    }

    @GetMapping("/bottledropempties/dashboard")
    public String dashboard(Model model) {
        model.addAttribute("transactions", service.findAll());
        return "bottledropempties/dashboard";
    }
}