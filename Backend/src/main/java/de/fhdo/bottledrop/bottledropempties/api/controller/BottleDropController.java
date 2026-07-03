package de.fhdo.bottledrop.bottledropempties.api.controller;

import de.fhdo.bottledrop.bottledropempties.application.dto.BottleDropResponse;
import de.fhdo.bottledrop.bottledropempties.application.dto.ScanBottleRequest;
import de.fhdo.bottledrop.bottledropempties.application.dto.StartBottleDropRequest;
import de.fhdo.bottledrop.bottledropempties.application.service.BottleDropApplicationService;
import de.fhdo.bottledrop.bottledropempties.application.service.BottleDropMapper;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/bottle-drop")
public class BottleDropController {

    private final BottleDropApplicationService service;

    public BottleDropController(BottleDropApplicationService service) {
        this.service = service;
    }

    @PostMapping("/start")
    public BottleDropResponse startTransaction(@RequestBody StartBottleDropRequest request) {
        return service.startTransaction(request);
    }

    @PostMapping("/{id}/scan")
    public BottleDropResponse scanBottle(
            @PathVariable String id,
            @RequestBody ScanBottleRequest request
    ) {
        return service.scanBottle(id, request);
    }

    @PostMapping("/{id}/complete")
    public BottleDropResponse completeTransaction(@PathVariable String id) {
        return service.completeTransaction(id);
    }

    @PostMapping("/{id}/transfer")
    public BottleDropResponse requestTransfer(@PathVariable String id) {
        return service.requestTransfer(id);
    }

    @GetMapping
    public List<BottleDropResponse> findAll() {
        return service.findAll()
                .stream()
                .map(BottleDropMapper::toResponse)
                .toList();
    }

    @GetMapping("/{id}")
    public BottleDropResponse findById(@PathVariable String id) {
        return BottleDropMapper.toResponse(service.findById(id));
    }
}