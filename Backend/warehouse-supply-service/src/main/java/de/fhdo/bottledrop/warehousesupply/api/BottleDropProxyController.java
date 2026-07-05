package de.fhdo.bottledrop.warehousesupply.api;

import de.fhdo.bottledrop.warehousesupply.infrastructure.client.BottleDropClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/external/bottle-drop")
public class BottleDropProxyController {

    private final BottleDropClient bottleDropClient;

    public BottleDropProxyController(BottleDropClient bottleDropClient) {
        this.bottleDropClient = bottleDropClient;
    }

    @GetMapping("/drop-points")
    public List<Map<String, Object>> getDropPoints() {
        return bottleDropClient.getDropPoints();
    }
}
