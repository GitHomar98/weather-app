package com.weatherapp.ui;

import com.weatherapp.exception.CityNotFoundException;
import com.weatherapp.exception.WeatherApiException;
import com.weatherapp.model.WeatherResult;
import com.weatherapp.service.WeatherService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.io.IOException;

public class WeatherFrame extends JFrame {

    private final WeatherService weatherService;

    private JTextField cityField;
    private JButton searchButton;
    private JTextArea outputArea;
    private JLabel statusLabel;

    public WeatherFrame(WeatherService weatherService) {
        this.weatherService = weatherService;
        initialize();
    }

    private void initialize() {
        setTitle("Weather App");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(720, 520);
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout(10, 10));
        root.setBorder(new EmptyBorder(12, 12, 12, 12));
        setContentPane(root);

        root.add(buildSearchPanel(), BorderLayout.NORTH);
        root.add(buildOutputPanel(), BorderLayout.CENTER);
        root.add(buildStatusPanel(), BorderLayout.SOUTH);
    }

    private JPanel buildSearchPanel() {
        JPanel panel = new JPanel(new BorderLayout(8, 0));

        cityField = new JTextField();
        cityField.setToolTipText("Inserisci una città");
        cityField.addActionListener(e -> searchWeather());

        searchButton = new JButton("Cerca");
        searchButton.addActionListener(e -> searchWeather());

        panel.add(new JLabel("Città:"), BorderLayout.WEST);
        panel.add(cityField, BorderLayout.CENTER);
        panel.add(searchButton, BorderLayout.EAST);

        return panel;
    }

    private JScrollPane buildOutputPanel() {
        outputArea = new JTextArea();
        outputArea.setEditable(false);
        outputArea.setLineWrap(true);
        outputArea.setWrapStyleWord(true);
        outputArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 14));
        outputArea.setText("Inserisci una città e premi Cerca.");

        return new JScrollPane(outputArea);
    }

    private JPanel buildStatusPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        statusLabel = new JLabel("Pronto.");
        panel.add(statusLabel, BorderLayout.WEST);
        return panel;
    }

    private void searchWeather() {
        String city;

        try {
            city = validateCity(cityField.getText());
        } catch (IllegalArgumentException e) {
            showError("Input non valido: " + e.getMessage());
            return;
        }

        setLoadingState(true);
        outputArea.setText("Recupero dati meteo per " + city + "...");

        SwingWorker<WeatherResult, Void> worker = new SwingWorker<>() {
            @Override
            protected WeatherResult doInBackground()
                    throws IOException, InterruptedException, CityNotFoundException, WeatherApiException {
                return weatherService.fetchWeatherByCityCached(city);
            }

            @Override
            protected void done() {
                try {
                    WeatherResult result = get();
                    outputArea.setText(WeatherFormatter.format(result));
                    statusLabel.setText("Dati caricati con successo.");
                } catch (Exception e) {
                    Throwable cause = e.getCause() != null ? e.getCause() : e;

                    if (cause instanceof IllegalArgumentException) {
                        showError("Input non valido: " + cause.getMessage());
                    } else if (cause instanceof CityNotFoundException) {
                        showError("Città non trovata: " + cause.getMessage());
                    } else if (cause instanceof WeatherApiException) {
                        showError("Errore del servizio meteo: " + cause.getMessage());
                    } else if (cause instanceof IOException) {
                        showError("Errore di comunicazione: " + cause.getMessage());
                    } else if (cause instanceof InterruptedException) {
                        Thread.currentThread().interrupt();
                        showError("Operazione interrotta.");
                    } else {
                        showError("Errore inatteso: " + cause.getClass().getSimpleName()
                                + " - " + cause.getMessage());
                    }
                } finally {
                    setLoadingState(false);
                }
            }
        };

        worker.execute();
    }

    private String validateCity(String city) {
        if (city == null) {
            throw new IllegalArgumentException("Il nome della città non può essere nullo.");
        }

        city = city.trim();

        if (city.isEmpty()) {
            throw new IllegalArgumentException("Inserisci il nome di una città.");
        }

        if (city.length() < 2) {
            throw new IllegalArgumentException("Il nome della città è troppo corto.");
        }

        if (city.length() > 58) {
            throw new IllegalArgumentException("Il nome della città è troppo lungo.");
        }

        return city;
    }

    private void setLoadingState(boolean loading) {
        cityField.setEnabled(!loading);
        searchButton.setEnabled(!loading);
        statusLabel.setText(loading ? "Caricamento..." : "Pronto.");
    }

    private void showError(String message) {
        outputArea.setText(message);
        statusLabel.setText("Errore.");
    }
}