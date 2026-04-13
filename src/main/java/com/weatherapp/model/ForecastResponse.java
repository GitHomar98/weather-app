package com.weatherapp.model;

public record ForecastResponse(
        CurrentData current,
        DailyData daily
) {
}