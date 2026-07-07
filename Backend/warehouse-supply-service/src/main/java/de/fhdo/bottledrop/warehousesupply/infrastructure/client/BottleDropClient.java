package de.fhdo.bottledrop.warehousesupply.infrastructure.client;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.client.circuitbreaker.CircuitBreakerFactory;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Component
public class BottleDropClient {

    private static final String BOTTLE_DROP_SERVICE =
            "http://DE.FHDO.BOTTLEDROP.EMPTIES";

    @Autowired
    private RestTemplate restTemplate;

    @Autowired
    private CircuitBreakerFactory circuitBreakerFactory;

    /**
     * Internal service-to-service authentication headers.
     */
    private HttpHeaders internalHeaders() {
        HttpHeaders headers = new HttpHeaders();
        headers.set("X-Internal-System", "true");
        headers.setContentType(MediaType.APPLICATION_JSON);
        return headers;
    }

    /**
     * Fetch all Drop Points from Bottle Drop service.
     */
    @SuppressWarnings("unchecked")
    public List<Map<String, Object>> getDropPoints() {

        return circuitBreakerFactory.create("getDropPoints").run(
                () -> {

                    String url = BOTTLE_DROP_SERVICE + "/api/drop-points";

                    try {

                        HttpEntity<Void> entity =
                                new HttpEntity<>(internalHeaders());

                        ResponseEntity<List> response =
                                restTemplate.exchange(
                                        url,
                                        HttpMethod.GET,
                                        entity,
                                        List.class
                                );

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

    /**
     * Notify Bottle Drop that empties have been collected
     * so current load can be decreased.
     */
    public void decreaseDropPointLoad(String dropPointId, int amount) {

        circuitBreakerFactory.create("decreaseDropPointLoad").run(
                () -> {

                    String url = BOTTLE_DROP_SERVICE
                            + "/api/drop-points/"
                            + dropPointId
                            + "/decrease-load";

                    try {

                        Map<String, Integer> payload =
                                Map.of("amount", amount);

                        HttpEntity<Map<String, Integer>> entity =
                                new HttpEntity<>(payload, internalHeaders());

                        restTemplate.exchange(
                                url,
                                HttpMethod.POST,
                                entity,
                                Void.class
                        );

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