package com.weatherapp.model;

public record CurrentData(
        String time,
        Double temperature_2m,
        Double wind_speed_10m,
        Integer weather_code
) {
}