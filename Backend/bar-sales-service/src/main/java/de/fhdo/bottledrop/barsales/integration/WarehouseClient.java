package de.fhdo.bottledrop.barsales.integration;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.client.circuitbreaker.CircuitBreakerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Component
@SuppressWarnings({"rawtypes", "unchecked"})
public class WarehouseClient {

    @Autowired
    private RestTemplate restTemplate;

    @Autowired
    private CircuitBreakerFactory circuitBreakerFactory;

    public boolean requestRefill(String barId, String beverageTypeId, int requestedQuantity) {
        return (boolean) circuitBreakerFactory.create("requestRefill").run(
            () -> {
                String warehouseId = "1";
                try {
                    ResponseEntity<java.util.List> response = restTemplate.getForEntity("http://warehouse-supply-service/api/warehouses", java.util.List.class);
                    java.util.List<java.util.Map<String, Object>> warehouses = response.getBody();
                    
                    if (warehouses == null || warehouses.isEmpty()) {
                        java.util.Map<String, String> newWarehouse = new java.util.HashMap<>();
                        newWarehouse.put("name", "Central Warehouse");
                        newWarehouse.put("location", "Dortmund");
                        ResponseEntity<java.util.Map> created = restTemplate.postForEntity("http://warehouse-supply-service/api/warehouses", newWarehouse, java.util.Map.class);
                        java.util.Map body = created.getBody();
                        if (body != null) {
                            warehouseId = (String) body.get("id");
                        }
                    } else {
                        warehouseId = (String) warehouses.get(0).get("id");
                    }
                } catch (Exception e) {
                    System.err.println("Could not setup warehouse: " + e.getMessage());
                }

                String url = "http://warehouse-supply-service/api/warehouses/" + warehouseId + "/refill-requests";
                java.util.Map<String, Object> payload = new java.util.HashMap<>();
                payload.put("barId", barId);
                payload.put("beverageTypeId", beverageTypeId);
                payload.put("requestedQuantity", requestedQuantity);
                
                try {
                    restTemplate.postForEntity(url, payload, String.class);
                    return true;
                } catch (Exception e) {
                    System.err.println("REST call failed: " + e.getMessage());
                    throw new RuntimeException("Call failed", e);
                }
            },
            t -> {
                System.err.println("Warehouse service is down. Fallback executed.");
                return false;
            }
        );
    }
}
