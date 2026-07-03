package de.fhdo.bottledrop.empties.api.controller;

import de.fhdo.bottledrop.empties.application.dto.BottleDropResponse;
import de.fhdo.bottledrop.empties.application.service.BottleDropApplicationService;
import de.fhdo.bottledrop.empties.application.service.BottleDropMapper;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/drop-points")
public class DropPointController {

    private final BottleDropApplicationService service;

    public DropPointController(BottleDropApplicationService service) {
        this.service = service;
    }

    @GetMapping
    public List<BottleDropResponse> findAllDropPoints() {
        return service.findAll()
                .stream()
                .map(BottleDropMapper::toResponse)
                .toList();
    }

    @GetMapping("/{dropPointId}")
    public List<BottleDropResponse> findByDropPointId(@PathVariable String dropPointId) {
        return service.findAll()
                .stream()
                .filter(transaction ->
                        transaction.getDropPoint().getDropPointId().equals(dropPointId)
                )
                .map(BottleDropMapper::toResponse)
                .toList();
    }
}