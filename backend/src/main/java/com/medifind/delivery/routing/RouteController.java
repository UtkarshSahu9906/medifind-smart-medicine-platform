package com.medifind.delivery.routing;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/delivery-routing")
public class RouteController {

    private final OsrmRoutingService routingService;

    public RouteController(OsrmRoutingService routingService) {
        this.routingService = routingService;
    }

    @GetMapping("/calculate")
    public ResponseEntity<RouteResponse> calculateRoute(
            @RequestParam double startLatitude,
            @RequestParam double startLongitude,
            @RequestParam double endLatitude,
            @RequestParam double endLongitude
    ) {
        return ResponseEntity.ok(
                routingService.calculateRoute(
                        startLatitude,
                        startLongitude,
                        endLatitude,
                        endLongitude
                )
        );
    }
}
