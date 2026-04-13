package com.weatherapp.model;

public record DailyData(
        String[] time,
        Double[] temperature_2m_max,
        Double[] temperature_2m_min,
        Double[] wind_speed_10m_max,
        Integer[] weather_code
) {
}