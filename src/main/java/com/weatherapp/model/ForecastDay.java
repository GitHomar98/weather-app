package com.weatherapp.model;

public record ForecastDay(
        String date,
        Double minTemperature,
        Double maxTemperature,
        Double maxWindSpeed,
        Integer weatherCode
) {
}