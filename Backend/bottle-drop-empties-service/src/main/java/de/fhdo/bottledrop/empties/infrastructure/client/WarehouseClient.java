package de.fhdo.bottledrop.empties.infrastructure.client;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.client.circuitbreaker.CircuitBreakerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class WarehouseClient {

    @Autowired
    private RestTemplate restTemplate;

    @Autowired
    private CircuitBreakerFactory circuitBreakerFactory;

    public boolean sendEmptiesTransfer(String sourceBottleDropPointId, int quantity) {
        return circuitBreakerFactory.create("sendEmptiesTransfer").run(
                () -> {
                    String warehouseId = findOrCreateWarehouse();

                    String url = "http://warehouse-supply-service/api/warehouses/"
                            + warehouseId
                            + "/empties";

                    Map<String, Object> payload = new HashMap<>();
                    payload.put("sourceBottleDropPointId", sourceBottleDropPointId);
                    payload.put("quantity", quantity);

                    try {
                        restTemplate.postForEntity(url, payload, String.class);
                        return true;
                    } catch (Exception e) {
                        System.err.println("Empties transfer REST call failed: " + e.getMessage());
                        throw new RuntimeException("Warehouse empties transfer failed", e);
                    }
                },
                throwable -> {
                    System.err.println("Warehouse service is unavailable. Empties transfer fallback executed.");
                    return false;
                }
        );
    }

    private String findOrCreateWarehouse() {
        String warehouseId = "1";

        try {
            ResponseEntity<List> response =
                    restTemplate.getForEntity(
                            "http://warehouse-supply-service/api/warehouses",
                            List.class
                    );

            List<Map<String, Object>> warehouses = response.getBody();

            if (warehouses == null || warehouses.isEmpty()) {
                Map<String, String> newWarehouse = new HashMap<>();
                newWarehouse.put("name", "Central Warehouse");
                newWarehouse.put("location", "Dortmund");

                ResponseEntity<Map> created =
                        restTemplate.postForEntity(
                                "http://warehouse-supply-service/api/warehouses",
                                newWarehouse,
                                Map.class
                        );

                warehouseId = String.valueOf(created.getBody().get("id"));
            } else {
                warehouseId = String.valueOf(warehouses.get(0).get("id"));
            }
        } catch (Exception e) {
            System.err.println("Could not setup warehouse: " + e.getMessage());
        }

        return warehouseId;
    }
}