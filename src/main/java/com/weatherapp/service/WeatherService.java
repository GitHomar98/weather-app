package com.weatherapp.service;

import com.google.gson.Gson;
import com.google.gson.JsonSyntaxException;
import com.weatherapp.client.WeatherHttpClient;
import com.weatherapp.exception.CityNotFoundException;
import com.weatherapp.exception.WeatherApiException;
import com.weatherapp.model.*;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.Locale;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

public class WeatherService {

    private static final String GEOCODING_API_BASE_URL = "https://geocoding-api.open-meteo.com/v1/search";
    private static final String FORECAST_API_BASE_URL = "https://api.open-meteo.com/v1/forecast";

    private static final Duration WEATHER_CACHE_TTL = Duration.ofHours(1);

    private final WeatherHttpClient httpClient;
    private final Gson gson;
    private final ConcurrentMap<String, CacheEntry<WeatherResult>> weatherCache;

    public WeatherService() {
    this(new WeatherHttpClient());
}

public WeatherService(WeatherHttpClient httpClient) {
    this.httpClient = httpClient;
    this.gson = new Gson();
    this.weatherCache = new ConcurrentHashMap<>();
}

    /**
     * Restituisce il meteo dalla cache se valido, altrimenti richiama l'API e aggiorna la cache.
     *
     * Thread-safe e multipiattaforma:
     * - usa solo strutture standard Java
     * - nessuna dipendenza da filesystem o OS
     * - adatta a desktop, server, Android compatibile con java.util.concurrent
     */
    public WeatherResult fetchWeatherByCityCached(String city) throws IOException, InterruptedException {
        String cacheKey = normalizeCacheKey(city);
        CacheEntry<WeatherResult> cachedEntry = weatherCache.get(cacheKey);

        if (cachedEntry != null && !cachedEntry.isExpired()) {
            System.out.println("Dati recuperati dalla cache:");
            return cachedEntry.value();
        }

        WeatherResult freshResult = fetchWeatherByCity(city);
        weatherCache.put(
                cacheKey,
                new CacheEntry<>(freshResult, Instant.now().plus(WEATHER_CACHE_TTL))
        );

        return freshResult;
    }

/**
 * Recupera i dati meteo completi per una città:
 * - risolve le coordinate tramite geocoding
 * - interroga l'API meteo usando latitudine e longitudine
 * - costruisce un oggetto {@link WeatherResult} con dati attuali e previsione giornaliera
 *
 * Flusso:
 * 1. fetchCoordinates(city)
 * 2. fetchForecast(latitude, longitude)
 * 3. validazione dati ricevuti (current e daily)
 * 4. mapping verso modello interno
 *
 * @param city nome della città inserito dall'utente (non nullo, validato a monte)
 * @return oggetto {@link WeatherResult} contenente meteo attuale e previsioni
 *
 * @throws IOException se si verifica un errore di rete durante le chiamate HTTP
 * @throws InterruptedException se il thread viene interrotto durante la richiesta HTTP
 * @throws CityNotFoundException se il geocoding non restituisce risultati per la città
 * @throws WeatherApiException se la risposta API è incompleta o non valida
 */
    public WeatherResult fetchWeatherByCity(String city) throws IOException, InterruptedException {
        GeocodingResult location = fetchCoordinates(city);
        ForecastResponse weather = fetchForecast(location.latitude(), location.longitude());

        if (weather.current() == null) {
            throw new WeatherApiException("La risposta meteo non contiene la sezione current.");
        }

        if (weather.daily() == null) {
            throw new WeatherApiException("La risposta meteo non contiene la sezione daily.");
        }

        CurrentData current = weather.current();
        ForecastDay[] forecastDays = buildForecastDays(weather.daily());

        return new WeatherResult(
                location.name(),
                location.country(),
                location.latitude(),
                location.longitude(),
                current.time(),
                current.temperature_2m(),
                current.wind_speed_10m(),
                current.weather_code(),
                forecastDays
        );
    }

/**
 * Recupera le coordinate geografiche (latitudine e longitudine) di una città
 * utilizzando l'API di geocoding Open-Meteo.
 *
 * Viene selezionato il primo risultato restituito dall'API come miglior match.
 * Se alcuni campi (nome, paese) non sono presenti, vengono applicati fallback.
 *
 * @param city nome della città da risolvere
 * @return oggetto {@link GeocodingResult} contenente nome, paese e coordinate
 *
 * @throws IOException se si verifica un errore di rete durante la chiamata HTTP
 * @throws InterruptedException se il thread viene interrotto durante la richiesta HTTP
 * @throws CityNotFoundException se nessun risultato viene restituito dall'API
 * @throws WeatherApiException se la risposta è malformata o mancano le coordinate
 */
    private GeocodingResult fetchCoordinates(String city) throws IOException, InterruptedException {
        String encodedCity = URLEncoder.encode(city, StandardCharsets.UTF_8);
        String url = GEOCODING_API_BASE_URL
                + "?name=" + encodedCity
                + "&count=1"
                + "&language=it"
                + "&format=json";

        String body = httpClient.get(url);
        GeocodingResponse response = parseJson(body, GeocodingResponse.class);

        if (response == null || response.results() == null || response.results().length == 0) {
            throw new CityNotFoundException(city);
        }

        GeocodingItem bestMatch = response.results()[0];

        if (bestMatch == null || bestMatch.latitude() == null || bestMatch.longitude() == null) {
            throw new WeatherApiException("Coordinate mancanti nella risposta di geocoding.");
        }

        String resolvedName = firstNonBlank(bestMatch.name(), city);
        String resolvedCountry = firstNonBlank(bestMatch.country(), "N/D");

        return new GeocodingResult(
                resolvedName,
                resolvedCountry,
                bestMatch.latitude(),
                bestMatch.longitude()
        );
    }

    /**
     * Recupera meteo attuale + previsione giornaliera per oggi e i prossimi 5 giorni.
     * In Open-Meteo forecast_days=6 include oggi come primo giorno.
     */
    private ForecastResponse fetchForecast(double latitude, double longitude)
            throws IOException, InterruptedException {

        String url = FORECAST_API_BASE_URL
                + "?latitude=" + latitude
                + "&longitude=" + longitude
                + "&current=temperature_2m,wind_speed_10m,weather_code"
                + "&daily=weather_code,temperature_2m_max,temperature_2m_min,wind_speed_10m_max"
                + "&timezone=auto"
                + "&forecast_days=6";

        String body = httpClient.get(url);
        return parseJson(body, ForecastResponse.class);
    }

/**
 * Costruisce l'array di {@link ForecastDay} a partire dai dati giornalieri
 * restituiti dall'API meteo.
 *
 * L'API fornisce più array paralleli (date, temperature, vento, codici meteo),
 * che devono essere combinati per indice per ottenere una previsione completa
 * per ciascun giorno.
 *
 * Per evitare errori di indice (array di lunghezze diverse), la dimensione finale
 * viene calcolata come il minimo tra le lunghezze degli array disponibili.
 *
 * @param daily dati giornalieri grezzi restituiti dall'API
 * @return array di {@link ForecastDay} con previsioni normalizzate
 *
 * @throws WeatherApiException se uno o più array necessari sono null
 */
    private ForecastDay[] buildForecastDays(DailyData daily) {
        String[] dates = daily.time();
        Double[] maxTemps = daily.temperature_2m_max();
        Double[] minTemps = daily.temperature_2m_min();
        Double[] maxWinds = daily.wind_speed_10m_max();
        Integer[] weatherCodes = daily.weather_code();

        if (dates == null || maxTemps == null || minTemps == null || maxWinds == null || weatherCodes == null) {
            throw new WeatherApiException("Dati giornalieri incompleti nella risposta meteo.");
        }

        int size = Math.min(
                Math.min(dates.length, maxTemps.length),
                Math.min(
                        Math.min(minTemps.length, maxWinds.length),
                        weatherCodes.length
                )
        );

        ForecastDay[] days = new ForecastDay[size];

        for (int i = 0; i < size; i++) {
            days[i] = new ForecastDay(
                    dates[i],
                    minTemps[i],
                    maxTemps[i],
                    maxWinds[i],
                    weatherCodes[i]
            );
        }

        return days;
    }

    private <T> T parseJson(String json, Class<T> type) {
        try {
            return gson.fromJson(json, type);
        } catch (JsonSyntaxException e) {
            throw new WeatherApiException("JSON non valido ricevuto dall'API.", e);
        }
    }

    private String normalizeCacheKey(String city) {
        return city.trim().toLowerCase(Locale.ROOT);
    }

    private String firstNonBlank(String preferred, String fallback) {
        return preferred != null && !preferred.isBlank() ? preferred : fallback;
    }

    private static class CacheEntry<T> {
        private final T value;
        private final Instant expiresAt;

        public CacheEntry(T value, Instant expiresAt) {
            this.value = value;
            this.expiresAt = expiresAt;
        }

        public T value() {
            return value;
        }

        public boolean isExpired() {
            return expiresAt == null || Instant.now().isAfter(expiresAt);
        }
    }
}