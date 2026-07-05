package de.fhdo.bottledrop.empties.api.controller;

import de.fhdo.bottledrop.empties.application.dto.BottleDropResponse;
import de.fhdo.bottledrop.empties.application.dto.DropPointResponse;
import de.fhdo.bottledrop.empties.application.service.BottleDropApplicationService;
import de.fhdo.bottledrop.empties.application.service.BottleDropMapper;
import de.fhdo.bottledrop.empties.domain.repository.DropPointRepository;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/drop-points")
public class DropPointController {

    private final DropPointRepository dropPointRepository;
    private final BottleDropApplicationService bottleDropService;

    public DropPointController(
            DropPointRepository dropPointRepository,
            BottleDropApplicationService bottleDropService
    ) {
        this.dropPointRepository = dropPointRepository;
        this.bottleDropService = bottleDropService;
    }

    @GetMapping
    public List<DropPointResponse> findAllDropPoints() {
        return dropPointRepository.findAll()
                .stream()
                .map(DropPointResponse::from)
                .toList();
    }

    @GetMapping("/{dropPointId}")
    public List<BottleDropResponse> findTransactionsByDropPointId(
            @PathVariable String dropPointId
    ) {
        return bottleDropService.findAll()
                .stream()
                .filter(transaction ->
                        transaction.getDropPoint().getDropPointId().equals(dropPointId)
                )
                .map(BottleDropMapper::toResponse)
                .toList();
    }

    @PostMapping("/{dropPointId}/decrease-load")
    public void decreaseLoad(
            @PathVariable String dropPointId,
            @RequestBody de.fhdo.bottledrop.empties.application.dto.DecreaseLoadRequest request
    ) {
        bottleDropService.decreaseDropPointLoad(dropPointId, request.amount());
    }
}