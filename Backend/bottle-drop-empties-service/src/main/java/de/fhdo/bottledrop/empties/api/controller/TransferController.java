package de.fhdo.bottledrop.empties.api.controller;

import de.fhdo.bottledrop.empties.application.dto.BottleDropResponse;
import de.fhdo.bottledrop.empties.application.service.BottleDropApplicationService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/bottle-drop")
public class TransferController {

    private final BottleDropApplicationService service;

    public TransferController(BottleDropApplicationService service) {
        this.service = service;
    }

    @PostMapping("/{id}/transfer")
    public BottleDropResponse requestTransfer(@PathVariable String id) {
        return service.requestTransfer(id);
    }
}