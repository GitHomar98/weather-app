package com.weatherapp.ui;

public final class WeatherCodeMapper {

    private WeatherCodeMapper() {
    }

    public static String getDescription(int code) {
        return switch (code) {
            case 0 -> "Cielo sereno";

            case 1 -> "Prevalentemente sereno";
            case 2 -> "Parzialmente nuvoloso";
            case 3 -> "Coperto";

            case 45 -> "Nebbia";
            case 48 -> "Nebbia con brina";

            case 51 -> "Pioviggine debole";
            case 53 -> "Pioviggine moderata";
            case 55 -> "Pioviggine intensa";

            case 56 -> "Pioviggine gelata debole";
            case 57 -> "Pioviggine gelata intensa";

            case 61 -> "Pioggia debole";
            case 63 -> "Pioggia moderata";
            case 65 -> "Pioggia forte";

            case 66 -> "Pioggia gelata debole";
            case 67 -> "Pioggia gelata forte";

            case 71 -> "Nevicata debole";
            case 73 -> "Nevicata moderata";
            case 75 -> "Nevicata intensa";
            case 77 -> "Granuli di neve";

            case 80 -> "Rovesci deboli";
            case 81 -> "Rovesci moderati";
            case 82 -> "Rovesci violenti";

            case 85 -> "Rovesci di neve deboli";
            case 86 -> "Rovesci di neve forti";

            case 95 -> "Temporale";
            case 96 -> "Temporale con grandine debole";
            case 99 -> "Temporale con grandine forte";

            default -> "Condizione meteo sconosciuta";
        };
    }
}