package com.medifind.delivery.routing;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

@Service
public class OsrmRoutingService {

    private final RestClient restClient;
    private final ObjectMapper objectMapper;

    public OsrmRoutingService(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;

        this.restClient = RestClient.builder()
                .baseUrl("https://router.project-osrm.org")
                .defaultHeader("Accept-Encoding", "identity")
                .build();
    }

    public RouteResponse calculateRoute(
            double startLatitude,
            double startLongitude,
            double endLatitude,
            double endLongitude
    ) {
        validateCoordinates(startLatitude, startLongitude);
        validateCoordinates(endLatitude, endLongitude);

        String response = restClient.get()
                .uri("/route/v1/driving/{coordinates}?overview=full&geometries=polyline",
                        startLongitude + "," + startLatitude + ";"
                                + endLongitude + "," + endLatitude)
                .retrieve()
                .body(String.class);

        try {
            JsonNode root = objectMapper.readTree(response);
            JsonNode routes = root.path("routes");

            if (routes.isEmpty()) {
                throw new IllegalArgumentException("No route found");
            }

            JsonNode route = routes.get(0);

            return new RouteResponse(
                    route.path("distance").asDouble() / 1000.0,
                    route.path("duration").asDouble() / 60.0,
                    route.path("geometry").asText()
            );

        } catch (IllegalArgumentException exception) {
            throw exception;
        } catch (Exception exception) {
            throw new IllegalStateException("Unable to process OSRM route response");
        }
    }

    private void validateCoordinates(double latitude, double longitude) {
        if (latitude < -90 || latitude > 90
                || longitude < -180 || longitude > 180) {
            throw new IllegalArgumentException("Invalid coordinates");
        }
    }
}