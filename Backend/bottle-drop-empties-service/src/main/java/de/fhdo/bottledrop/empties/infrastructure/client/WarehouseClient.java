package de.fhdo.bottledrop.empties.infrastructure.client;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.client.circuitbreaker.CircuitBreakerFactory;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
@SuppressWarnings({"rawtypes", "unchecked"})
public class WarehouseClient {

    @Autowired
    private RestTemplate restTemplate;

    @Autowired
    private CircuitBreakerFactory circuitBreakerFactory;

    private HttpHeaders internalHeaders() {
        HttpHeaders headers = new HttpHeaders();
        headers.set("X-Internal-System", "true");
        headers.setContentType(MediaType.APPLICATION_JSON);
        return headers;
    }

    public boolean sendEmptiesTransfer(String sourceBottleDropPointId, int quantity) {
        return (boolean) circuitBreakerFactory.create("sendEmptiesTransfer").run(
                () -> {
                    String warehouseId = findOrCreateWarehouse();

                    String url = "http://warehouse-supply-service/api/warehouses/"
                            + warehouseId
                            + "/empties";

                    Map<String, Object> payload = new HashMap<>();
                    payload.put("sourceBottleDropPointId", sourceBottleDropPointId);
                    payload.put("quantity", quantity);

                    try {
                        HttpEntity<Map<String, Object>> entity =
                                new HttpEntity<>(payload, internalHeaders());

                        restTemplate.exchange(
                                url,
                                HttpMethod.POST,
                                entity,
                                String.class
                        );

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
            HttpEntity<Void> entity = new HttpEntity<>(internalHeaders());

            ResponseEntity<List> response =
                    restTemplate.exchange(
                            "http://warehouse-supply-service/api/warehouses",
                            HttpMethod.GET,
                            entity,
                            List.class
                    );

            List<Map<String, Object>> warehouses = response.getBody();

            if (warehouses == null || warehouses.isEmpty()) {
                Map<String, String> newWarehouse = new HashMap<>();
                newWarehouse.put("name", "Central Warehouse");
                newWarehouse.put("location", "Dortmund");

                HttpEntity<Map<String, String>> createEntity =
                        new HttpEntity<>(newWarehouse, internalHeaders());

                ResponseEntity<Map> created =
                        restTemplate.exchange(
                                "http://warehouse-supply-service/api/warehouses",
                                HttpMethod.POST,
                                createEntity,
                                Map.class
                        );

                Map body = created.getBody();
                if (body != null) {
                    warehouseId = String.valueOf(body.get("id"));
                }
            } else {
                warehouseId = String.valueOf(warehouses.get(0).get("id"));
            }
        } catch (Exception e) {
            System.err.println("Could not setup warehouse: " + e.getMessage());
        }

        return warehouseId;
    }
}