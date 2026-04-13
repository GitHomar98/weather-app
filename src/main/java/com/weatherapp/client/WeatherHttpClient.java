package com.weatherapp.client;

import com.weatherapp.exception.WeatherApiException;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;

/**
 * Client HTTP base per effettuare richieste GET.
 *
 * Responsabilità:
 * - eseguire chiamate HTTP
 * - gestire status code non validi
 * - restituire il body della risposta
 *
 * Non si occupa di:
 * - parsing JSON
 * - logica di dominio
 */
public class WeatherHttpClient {

    private final java.net.http.HttpClient client;

    public WeatherHttpClient() {
        this.client = java.net.http.HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();
    }

    public WeatherHttpClient(java.net.http.HttpClient client) {
        this.client = client;
    }

    /**
     * Esegue una richiesta GET verso l'URL specificato.
     *
     * @param url endpoint completo
     * @return body della risposta HTTP
     *
     * @throws IOException errore di rete
     * @throws InterruptedException thread interrotto
     * @throws WeatherApiException se lo status HTTP non è 2xx
     */
    public String get(String url) throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .timeout(Duration.ofSeconds(15))
                .header("Accept", "application/json")
                .header("User-Agent", "WeatherApp/1.0")
                .GET()
                .build();

        HttpResponse<String> response = client.send(
                request,
                HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8)
        );

        if (response.statusCode() < 200 || response.statusCode() >= 300) {
            throw new WeatherApiException(
                    "HTTP " + response.statusCode() + " chiamando " + request.uri()
            );
        }

        return response.body();
    }
}