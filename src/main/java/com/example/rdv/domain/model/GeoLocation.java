package com.example.rdv.domain.model;

public record GeoLocation(double latitude, double longitude) {

    public double distanceTo(GeoLocation other) {
        final double earthRadiusKm = 6371.0;
        double latDistance = Math.toRadians(other.latitude() - latitude);
        double lonDistance = Math.toRadians(other.longitude() - longitude);
        double a = Math.sin(latDistance / 2) * Math.sin(latDistance / 2)
                + Math.cos(Math.toRadians(latitude))
                * Math.cos(Math.toRadians(other.latitude()))
                * Math.sin(lonDistance / 2)
                * Math.sin(lonDistance / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return earthRadiusKm * c;
    }
}
