package com.weatherapp.model;

public record GeocodingResult(
        String name,
        String country,
        double latitude,
        double longitude
) {
}