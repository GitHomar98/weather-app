package com.weatherapp;

import com.weatherapp.service.WeatherService;
import com.weatherapp.ui.WeatherFrame;

import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            WeatherService weatherService = new WeatherService();
            WeatherFrame frame = new WeatherFrame(weatherService);
            frame.setVisible(true);
        });
    }
}