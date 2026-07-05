package de.fhdo.bottledrop.warehousesupply.infrastructure.client;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.client.circuitbreaker.CircuitBreakerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Component
public class BottleDropClient {

    @Autowired
    private RestTemplate restTemplate;

    @Autowired
    private CircuitBreakerFactory circuitBreakerFactory;

    public List<Map<String, Object>> getDropPoints() {
        return circuitBreakerFactory.create("getDropPoints").run(
                () -> {
                    String url = "http://de.fhdo.bottledrop.empties/api/drop-points";
                    
                    try {
                        ResponseEntity<List> response = restTemplate.getForEntity(url, List.class);
                        if (response.getBody() != null) {
                            return (List<Map<String, Object>>) response.getBody();
                        }
                        return new ArrayList<>();
                    } catch (Exception e) {
                        System.err.println("Fetching drop points failed: " + e.getMessage());
                        throw new RuntimeException("Fetching drop points failed", e);
                    }
                },
                throwable -> {
                    System.err.println("Bottle Drop service is unavailable. Fallback executed.");
                    return new ArrayList<>();
                }
        );
    }

    public void decreaseDropPointLoad(String dropPointId, int amount) {
        circuitBreakerFactory.create("decreaseDropPointLoad").run(
                () -> {
                    String url = "http://de.fhdo.bottledrop.empties/api/drop-points/" + dropPointId + "/decrease-load";
                    
                    try {
                        Map<String, Integer> payload = Map.of("amount", amount);
                        restTemplate.postForEntity(url, payload, Void.class);
                        return null;
                    } catch (Exception e) {
                        System.err.println("Decreasing drop point load failed: " + e.getMessage());
                        throw new RuntimeException("Decreasing drop point load failed", e);
                    }
                },
                throwable -> {
                    System.err.println("Bottle Drop service is unavailable. Load not decreased. Fallback executed.");
                    return null;
                }
        );
    }
}
