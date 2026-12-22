package com.medifind.delivery.routing;

public class RouteResponse {

    private final double distanceKm;
    private final double durationMinutes;
    private final String geometry;

    public RouteResponse(
            double distanceKm,
            double durationMinutes,
            String geometry
    ) {
        this.distanceKm = distanceKm;
        this.durationMinutes = durationMinutes;
        this.geometry = geometry;
    }

    public double getDistanceKm() {
        return distanceKm;
    }

    public double getDurationMinutes() {
        return durationMinutes;
    }

    public String getGeometry() {
        return geometry;
    }
}
