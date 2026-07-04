package de.fhdo.bottledrop.empties.api.controller;

import de.fhdo.bottledrop.empties.application.dto.BottleDropResponse;
import de.fhdo.bottledrop.empties.application.dto.ScanBottleRequest;
import de.fhdo.bottledrop.empties.application.dto.StartBottleDropRequest;
import de.fhdo.bottledrop.empties.application.service.BottleDropApplicationService;
import de.fhdo.bottledrop.empties.application.service.BottleDropMapper;
import jakarta.validation.Valid;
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
    public BottleDropResponse startTransaction(
            @Valid @RequestBody StartBottleDropRequest request
    ) {
        return service.startTransaction(request);
    }

    @PostMapping("/{id}/scan")
    public BottleDropResponse scanBottle(
            @PathVariable String id,
            @Valid @RequestBody ScanBottleRequest request
    ) {
        return service.scanBottle(id, request);
    }

    @PostMapping("/{id}/complete")
    public BottleDropResponse completeTransaction(@PathVariable String id) {
        return service.completeTransaction(id);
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