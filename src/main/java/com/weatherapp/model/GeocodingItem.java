package com.weatherapp.model;

public record GeocodingItem(
        String name,
        String country,
        Double latitude,
        Double longitude
) {
}