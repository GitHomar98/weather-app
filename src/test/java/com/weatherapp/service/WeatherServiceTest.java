package com.weatherapp.service;

import com.weatherapp.exception.CityNotFoundException;
import com.weatherapp.exception.WeatherApiException;
import com.weatherapp.http.HttpClient;
import com.weatherapp.model.WeatherResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.*;

class WeatherServiceTest {

    private HttpClient httpClient;
    private WeatherService weatherService;

    @BeforeEach
    void setUp() {
        httpClient = mock(HttpClient.class);
        weatherService = new WeatherService(httpClient);
    }

    @Test
    void fetchWeatherByCity_shouldReturnWeatherResult_whenApisReturnValidResponses() throws Exception {
        when(httpClient.get(argThat(url -> url.contains("geocoding-api.open-meteo.com"))))
                .thenReturn(validGeocodingResponse());

        when(httpClient.get(argThat(url -> url.contains("api.open-meteo.com/v1/forecast"))))
                .thenReturn(validForecastResponse());

        WeatherResult result = weatherService.fetchWeatherByCity("Milano");

        assertNotNull(result);
        verify(httpClient, times(1)).get(argThat(url -> url.contains("geocoding-api.open-meteo.com")));
        verify(httpClient, times(1)).get(argThat(url -> url.contains("api.open-meteo.com/v1/forecast")));
    }

    @Test
    void fetchWeatherByCity_shouldThrowCityNotFoundException_whenGeocodingHasNoResults() throws Exception {
        when(httpClient.get(argThat(url -> url.contains("geocoding-api.open-meteo.com"))))
                .thenReturn("""
                        {
                          "results": []
                        }
                        """);

        assertThrows(
                CityNotFoundException.class,
                () -> weatherService.fetchWeatherByCity("CittaInesistente")
        );

        verify(httpClient, times(1)).get(argThat(url -> url.contains("geocoding-api.open-meteo.com")));
        verify(httpClient, never()).get(argThat(url -> url.contains("api.open-meteo.com/v1/forecast")));
    }

    @Test
    void fetchWeatherByCity_shouldThrowWeatherApiException_whenCurrentSectionIsMissing() throws Exception {
        when(httpClient.get(argThat(url -> url.contains("geocoding-api.open-meteo.com"))))
                .thenReturn(validGeocodingResponse());

        when(httpClient.get(argThat(url -> url.contains("api.open-meteo.com/v1/forecast"))))
                .thenReturn(forecastWithoutCurrentResponse());

        assertThrows(
                WeatherApiException.class,
                () -> weatherService.fetchWeatherByCity("Milano")
        );

        verify(httpClient, times(1)).get(argThat(url -> url.contains("geocoding-api.open-meteo.com")));
        verify(httpClient, times(1)).get(argThat(url -> url.contains("api.open-meteo.com/v1/forecast")));
    }

    @Test
    void fetchWeatherByCity_shouldThrowWeatherApiException_whenDailySectionIsMissing() throws Exception {
        when(httpClient.get(argThat(url -> url.contains("geocoding-api.open-meteo.com"))))
                .thenReturn(validGeocodingResponse());

        when(httpClient.get(argThat(url -> url.contains("api.open-meteo.com/v1/forecast"))))
                .thenReturn(forecastWithoutDailyResponse());

        assertThrows(
                WeatherApiException.class,
                () -> weatherService.fetchWeatherByCity("Milano")
        );

        verify(httpClient, times(1)).get(argThat(url -> url.contains("geocoding-api.open-meteo.com")));
        verify(httpClient, times(1)).get(argThat(url -> url.contains("api.open-meteo.com/v1/forecast")));
    }

    @Test
    void fetchWeatherByCity_shouldThrowWeatherApiException_whenDailyArraysAreIncomplete() throws Exception {
        when(httpClient.get(argThat(url -> url.contains("geocoding-api.open-meteo.com"))))
                .thenReturn(validGeocodingResponse());

        when(httpClient.get(argThat(url -> url.contains("api.open-meteo.com/v1/forecast"))))
                .thenReturn(forecastWithIncompleteDailyDataResponse());

        assertThrows(
                WeatherApiException.class,
                () -> weatherService.fetchWeatherByCity("Milano")
        );

        verify(httpClient, times(1)).get(argThat(url -> url.contains("geocoding-api.open-meteo.com")));
        verify(httpClient, times(1)).get(argThat(url -> url.contains("api.open-meteo.com/v1/forecast")));
    }

    @Test
    void fetchWeatherByCityCached_shouldUseCache_onSecondCall() throws Exception {
        when(httpClient.get(argThat(url -> url.contains("geocoding-api.open-meteo.com"))))
                .thenReturn(validGeocodingResponse());

        when(httpClient.get(argThat(url -> url.contains("api.open-meteo.com/v1/forecast"))))
                .thenReturn(validForecastResponse());

        WeatherResult firstResult = weatherService.fetchWeatherByCityCached("Milano");
        WeatherResult secondResult = weatherService.fetchWeatherByCityCached("Milano");

        assertNotNull(firstResult);
        assertSame(firstResult, secondResult);

        verify(httpClient, times(1)).get(argThat(url -> url.contains("geocoding-api.open-meteo.com")));
        verify(httpClient, times(1)).get(argThat(url -> url.contains("api.open-meteo.com/v1/forecast")));
    }

    private String validGeocodingResponse() {
        return """
                {
                  "results": [
                    {
                      "name": "Milano",
                      "country": "Italia",
                      "latitude": 45.4642,
                      "longitude": 9.1900
                    }
                  ]
                }
                """;
    }

    private String validForecastResponse() {
        return """
                {
                  "current": {
                    "time": "2026-04-12T12:00",
                    "temperature_2m": 18.5,
                    "wind_speed_10m": 7.2,
                    "weather_code": 3
                  },
                  "daily": {
                    "time": ["2026-04-12", "2026-04-13"],
                    "temperature_2m_max": [20.0, 21.5],
                    "temperature_2m_min": [11.0, 12.5],
                    "wind_speed_10m_max": [14.0, 16.5],
                    "weather_code": [3, 2]
                  }
                }
                """;
    }

    private String forecastWithoutCurrentResponse() {
        return """
                {
                  "daily": {
                    "time": ["2026-04-12"],
                    "temperature_2m_max": [20.0],
                    "temperature_2m_min": [11.0],
                    "wind_speed_10m_max": [14.0],
                    "weather_code": [3]
                  }
                }
                """;
    }

    private String forecastWithoutDailyResponse() {
        return """
                {
                  "current": {
                    "time": "2026-04-12T12:00",
                    "temperature_2m": 18.5,
                    "wind_speed_10m": 7.2,
                    "weather_code": 3
                  }
                }
                """;
    }

    private String forecastWithIncompleteDailyDataResponse() {
        return """
                {
                  "current": {
                    "time": "2026-04-12T12:00",
                    "temperature_2m": 18.5,
                    "wind_speed_10m": 7.2,
                    "weather_code": 3
                  },
                  "daily": {
                    "time": ["2026-04-12"],
                    "temperature_2m_max": null,
                    "temperature_2m_min": [11.0],
                    "wind_speed_10m_max": [14.0],
                    "weather_code": [3]
                  }
                }
                """;
    }
}