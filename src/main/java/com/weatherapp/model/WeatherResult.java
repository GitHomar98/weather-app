package com.weatherapp.model;

public record WeatherResult(
        String cityName,
        String country,
        double latitude,
        double longitude,
        String time,
        Double temperature,
        Double windSpeed,
        Integer weatherCode,
        ForecastDay[] forecastDays
) {
}