# 🌦️ Weather App (Java CLI)

Applicazione Java desktop, fatta con IA, per le previsioni del meteo della città cercata.

Pensata per essere semplice, leggibile e utile anche a sviluppatori alle prime armi.

---

## 🚀 Cosa fa

- Chiede all'utente il nome di una città
- Recupera le coordinate geografiche tramite API di geocoding
- Recupera il meteo corrente tramite API Open-Meteo
- Mostra i risultati in console

---

## 🧠 Come funziona (in breve)

1. Input utente da barra di ricerca
2. Validazione del nome della città
3. Chiamata API geocoding, da cui ottiene latitudine/longitudine
4. Chiamata API meteo, da cui ottiene dati correnti
5. Stampa dei risultati

---

## 🛠️ Tecnologie utilizzate

- Java 17
- Swing
- HttpClient (java.net.http)
- Gson (per parsing JSON)
- API Open-Meteo
- JUnit 5 + Mockito (test automatici)

---

## 📦 Struttura del progetto

```
com.weatherapp
├── Main.java
├── service/
│ └── WeatherService.java
├── client/
│ └── WeatherHttpClient.java
├── model/
│ ├── WeatherResult.java
│ ├── ForecastDay.java
│ ├── GeocodingResult.java
│ ├── GeocodingResponse.java
│ ├── GeocodingItem.java
│ ├── ForecastResponse.java
│ ├── CurrentData.java
│ └── DailyData.java
├── ui/
│ ├── WeatherFrame.java
│ ├── WeatherFormatter.java
│ ├── WeatherCodeMapper.java
└── exception/
  ├── WeatherApiException.java
  └── CityNotFoundException.java
```

---

## ▶️ Come eseguire

### 1. Clona il progetto
```
git clone https://github.com/GitHomar98/weather-app
cd weather-app
```

### 2. Compila
```
mvn clean install
```

### 3. Esegui
```
..\WeatherApp\output\WeatherApp\WeatherApp.exe
```

---

## 💻 Esempio di utilizzo

```
Città: (es. Milano)

Città: Milano
Paese: Italia
Coordinate: 45,4643, 9,1895
Orario locale rilevazione: 2026-04-12T15:15
Temperatura attuale: 18.4 °C
Vento attuale: 13.1 km/h
Meteo attuale: Pioggia debole

Previsioni giornaliere:
- Oggi - 2026-04-12
  Min: 12.0 °C
  Max: 18.5 °C
  Vento max: 13.6 km/h
  Meteo: Rovesci deboli
- Tra 1 giorno/-i - 2026-04-13
  Min: 12.5 °C
  Max: 18.7 °C
  Vento max: 24.8 km/h
  Meteo: Pioggia debole
- Tra 2 giorno/-i - 2026-04-14
  Min: 12.4 °C
  Max: 18.3 °C
  Vento max: 13.0 km/h
  Meteo: Rovesci deboli
- Tra 3 giorno/-i - 2026-04-15
  Min: 13.2 °C
  Max: 21.6 °C
  Vento max: 11.3 km/h
  Meteo: Coperto
- Tra 4 giorno/-i - 2026-04-16
  Min: 14.0 °C
  Max: 23.2 °C
  Vento max: 7.0 km/h
  Codice meteo: 3
- Tra 5 giorno/-i - 2026-04-17
  Min: 15.0 °C
  Max: 22.3 °C
  Vento max: 9.6 km/h
  Meteo: Parzialmente nuvoloso
```

---

## ⚠️ Gestione errori

L'app gestisce:

- Input non valido
- Città non trovata
- Errori API (HTTP o JSON)
- Errori imprevisti

---

## 🧪 Dipendenze Maven

Assicurati di avere nel tuo `pom.xml`:

```
<dependency>
  <groupId>com.google.code.gson</groupId>
  <artifactId>gson</artifactId>
  <version>2.10.1</version>
</dependency>
```

---

## 📌 Note per sviluppatori

- Il codice è organizzato per responsabilità:
  - `Main` → gestione input/output (console)
  - `service` → logica applicativa
  - `http` → gestione chiamate HTTP (`WeatherHttpClient`)
  - `model` → strutture dati
  - `exception` → gestione errori

- Il flusso principale è semplice:
  input utente → validazione → chiamata al service → client HTTP → API → mapping → stampa risultato

- Le chiamate HTTP sono incapsulate in `WeatherHttpClient`
  - `WeatherService` non conosce i dettagli delle request HTTP
  - questo rende il codice più testabile e modulare

- `WeatherService` è responsabile di:
  - orchestrare le chiamate (geocoding + forecast)
  - validare i dati ricevuti
  - costruire il risultato finale

- Le eccezioni sono gestite in modo esplicito per distinguere:
  - input non valido
  - città non trovata
  - errori API o di rete

- Le docstring sono presenti nei metodi principali per spiegare:
  - cosa fanno
  - quando falliscono

---

## 🧪 Test automatici

Il progetto include test unitari per:

- `WeatherService`
  - gestione cache
  - validazione risposte API
  - gestione errori

- `WeatherHttpClient`
  - gestione status HTTP
  - propagazione errori di rete

Tecnologie utilizzate:
- JUnit 5
- Mockito

I test non effettuano chiamate reali alle API:
- le risposte HTTP sono simulate (mock)
- questo garantisce velocità e affidabilità


## 🔮 Possibili miglioramenti

- Separare ulteriormente la logica:
  -  Estrarre client dedicati per dominio:
  - `GeocodingClient`
  - `ForecastClient`

- Migliorare la gestione della configurazione:
  - spostare URL API, timeout e cache TTL in una classe di configurazione

- Introdurre logging strutturato:
  - sostituire `System.out` / `System.err` con un logger (es. SLF4J)
  - distinguere output utente e log tecnici
  
- Migliorare la testabilità:
  - eliminare completamente dipendenze concrete nei service
  
- Introdurre Dependency Injection completa
  - rendere tutte le dipendenze esplicite (client, parser, cache)

- Migliorare la gestione della cache:
  - estrarre una classe dedicata (es. `WeatherCache`)
  - supportare strategie diverse (in-memory, persistente)

- Migliorare l’UI

---

## 👤 Autore

Omar Ceruti
