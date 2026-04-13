package com.weatherapp.client;

import com.weatherapp.exception.WeatherApiException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class WeatherHttpClientTest {

    private java.net.http.HttpClient nativeHttpClient;
    private WeatherHttpClient weatherHttpClient;

    @BeforeEach
    void setUp() {
        nativeHttpClient = mock(java.net.http.HttpClient.class);
        weatherHttpClient = new WeatherHttpClient(nativeHttpClient);
    }

    @Test
    void get_shouldReturnResponseBody_whenStatusIs2xx() throws IOException, InterruptedException {
        HttpResponse<String> response = mock(HttpResponse.class);

        when(response.statusCode()).thenReturn(200);
        when(response.body()).thenReturn("{\"ok\":true}");

        when(nativeHttpClient.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class)))
                .thenReturn(response);

        String result = weatherHttpClient.get("https://example.com/test");

        assertEquals("{\"ok\":true}", result);
        verify(nativeHttpClient, times(1))
                .send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class));
    }

    @Test
    void get_shouldThrowWeatherApiException_whenStatusIsNot2xx() throws IOException, InterruptedException {
        HttpResponse<String> response = mock(HttpResponse.class);

        when(response.statusCode()).thenReturn(404);
        when(response.body()).thenReturn("Not Found");

        when(nativeHttpClient.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class)))
                .thenReturn(response);

        WeatherApiException exception = assertThrows(
                WeatherApiException.class,
                () -> weatherHttpClient.get("https://example.com/test")
        );

        assertTrue(exception.getMessage().contains("HTTP 404"));
        verify(nativeHttpClient, times(1))
                .send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class));
    }

    @Test
    void get_shouldPropagateIOException() throws IOException, InterruptedException {
        when(nativeHttpClient.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class)))
                .thenThrow(new IOException("Errore di rete"));

        IOException exception = assertThrows(
                IOException.class,
                () -> weatherHttpClient.get("https://example.com/test")
        );

        assertEquals("Errore di rete", exception.getMessage());
        verify(nativeHttpClient, times(1))
                .send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class));
    }

    @Test
    void get_shouldPropagateInterruptedException() throws IOException, InterruptedException {
        when(nativeHttpClient.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class)))
                .thenThrow(new InterruptedException("Thread interrotto"));

        InterruptedException exception = assertThrows(
                InterruptedException.class,
                () -> weatherHttpClient.get("https://example.com/test")
        );

        assertEquals("Thread interrotto", exception.getMessage());
        verify(nativeHttpClient, times(1))
                .send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class));
    }
}