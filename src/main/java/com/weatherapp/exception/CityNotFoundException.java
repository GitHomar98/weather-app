package com.weatherapp.exception;

import java.util.Objects;

public class CityNotFoundException extends RuntimeException {

    public CityNotFoundException(String city) {
        super(Objects.requireNonNullElse(city, "Città non trovata: " + city));
    }
}