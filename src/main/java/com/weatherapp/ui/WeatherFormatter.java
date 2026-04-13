package com.weatherapp.ui;

import com.weatherapp.model.ForecastDay;
import com.weatherapp.model.WeatherResult;

public final class WeatherFormatter {

    private WeatherFormatter() {
    }

    public static String format(WeatherResult result) {
        StringBuilder sb = new StringBuilder();

        sb.append("Città: ").append(result.cityName()).append('\n');
        sb.append("Paese: ").append(result.country()).append('\n');
        sb.append(String.format("Coordinate: %.4f, %.4f%n", result.latitude(), result.longitude()));
        sb.append("Orario locale rilevazione: ").append(result.time()).append('\n');
        sb.append("Temperatura attuale: ").append(result.temperature()).append(" °C").append('\n');
        sb.append("Vento attuale: ").append(result.windSpeed()).append(" km/h").append('\n');
        sb.append("Meteo attuale: ")
                .append(WeatherCodeMapper.getDescription(result.weatherCode()));

        sb.append('\n');
        sb.append("Previsioni giornaliere:").append('\n');

        ForecastDay[] forecastDays = result.forecastDays();
        if (forecastDays == null || forecastDays.length == 0) {
            sb.append("Nessuna previsione disponibile.");
            return sb.toString();
        }

        for (int i = 0; i < forecastDays.length; i++) {
            ForecastDay day = forecastDays[i];
            String label = (i == 0) ? "Oggi" : "Tra " + i + " giorno/-i";

            sb.append('\n');
            sb.append("- ").append(label).append(" - ").append(day.date()).append('\n');
            sb.append("  Min: ").append(day.minTemperature()).append(" °C").append('\n');
            sb.append("  Max: ").append(day.maxTemperature()).append(" °C").append('\n');
            sb.append("  Vento max: ").append(day.maxWindSpeed()).append(" km/h").append('\n');
            sb.append("  Meteo: ")
                    .append(WeatherCodeMapper.getDescription(day.weatherCode()));
        }

        return sb.toString();
    }
}