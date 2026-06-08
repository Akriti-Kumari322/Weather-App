package com.weather;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

public class WeatherService {

    // Replace with your actual API key from https://openweathermap.org/api
    private static final String API_KEY = "3f48396e760a9d3d346c4db024b33c1e";
    private static final String BASE_URL = "https://api.openweathermap.org/data/2.5/weather";

    public WeatherData getWeatherByCity(String city) throws Exception {
        String encodedCity = URLEncoder.encode(city, StandardCharsets.UTF_8);
        String urlStr = BASE_URL + "?q=" + encodedCity
                + "&appid=" + API_KEY
                + "&units=metric";

        String jsonResponse = fetchData(urlStr);
        return parseWeatherData(jsonResponse);
    }

    public WeatherData getWeatherByCoords(double lat, double lon) throws Exception {
        String urlStr = BASE_URL + "?lat=" + lat + "&lon=" + lon
                + "&appid=" + API_KEY
                + "&units=metric";

        String jsonResponse = fetchData(urlStr);
        return parseWeatherData(jsonResponse);
    }

    private String fetchData(String urlStr) throws Exception {
        URL url = new URL(urlStr);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("GET");
        conn.setConnectTimeout(5000);
        conn.setReadTimeout(5000);

        int responseCode = conn.getResponseCode();
        if (responseCode == 404) throw new Exception("City not found.");
        if (responseCode == 401) throw new Exception("Invalid API key. Please check your API key.");
        if (responseCode != 200) throw new Exception("Error fetching data. Code: " + responseCode);

        BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream()));
        StringBuilder sb = new StringBuilder();
        String line;
        while ((line = br.readLine()) != null) sb.append(line);
        br.close();
        return sb.toString();
    }

    // ── Minimal hand-rolled JSON parser (no external libs needed) ──────────
    private WeatherData parseWeatherData(String json) throws Exception {
        WeatherData data = new WeatherData();

        data.setCityName(extractString(json, "\"name\""));
        data.setCountry(extractNestedString(json, "sys", "country"));
        data.setDescription(extractFirstInArray(json, "weather", "description"));
        data.setIconCode(extractFirstInArray(json, "weather", "icon"));

        String main = extractBlock(json, "main");
        data.setTemperature(extractDouble(main, "temp"));
        data.setFeelsLike(extractDouble(main, "feels_like"));
        data.setTempMin(extractDouble(main, "temp_min"));
        data.setTempMax(extractDouble(main, "temp_max"));
        data.setHumidity(extractInt(main, "humidity"));
        data.setPressure(extractInt(main, "pressure"));

        String wind = extractBlock(json, "wind");
        data.setWindSpeed(extractDouble(wind, "speed"));

        String clouds = extractBlock(json, "clouds");
        data.setCloudiness(extractInt(clouds, "all"));

        data.setVisibility(extractLong(json, "visibility"));

        String sys = extractBlock(json, "sys");
        data.setSunrise(extractLong(sys, "sunrise"));
        data.setSunset(extractLong(sys, "sunset"));

        return data;
    }

    private String extractBlock(String json, String key) {
        int start = json.indexOf("\"" + key + "\"");
        if (start == -1) return "{}";
        int braceOpen = json.indexOf("{", start);
        if (braceOpen == -1) return "{}";
        int depth = 0;
        for (int i = braceOpen; i < json.length(); i++) {
            if (json.charAt(i) == '{') depth++;
            else if (json.charAt(i) == '}') {
                depth--;
                if (depth == 0) return json.substring(braceOpen, i + 1);
            }
        }
        return "{}";
    }

    private String extractString(String json, String key) {
        int idx = json.indexOf(key);
        if (idx == -1) return "";
        int colon = json.indexOf(":", idx);
        int q1 = json.indexOf("\"", colon + 1);
        int q2 = json.indexOf("\"", q1 + 1);
        return json.substring(q1 + 1, q2);
    }

    private String extractNestedString(String json, String block, String key) {
        return extractString(extractBlock(json, block), "\"" + key + "\"");
    }

    private String extractFirstInArray(String json, String arrayKey, String field) {
        int arrStart = json.indexOf("\"" + arrayKey + "\"");
        if (arrStart == -1) return "";
        int bracket = json.indexOf("[", arrStart);
        int brace = json.indexOf("{", bracket);
        int end = json.indexOf("}", brace);
        String first = json.substring(brace, end + 1);
        return extractString(first, "\"" + field + "\"");
    }

    private double extractDouble(String json, String key) {
        try {
            int idx = json.indexOf("\"" + key + "\"");
            if (idx == -1) return 0;
            int colon = json.indexOf(":", idx);
            int start = colon + 1;
            while (start < json.length() && json.charAt(start) == ' ') start++;
            int end = start;
            while (end < json.length() && (Character.isDigit(json.charAt(end))
                    || json.charAt(end) == '.' || json.charAt(end) == '-')) end++;
            return Double.parseDouble(json.substring(start, end));
        } catch (Exception e) { return 0; }
    }

    private int extractInt(String json, String key) { return (int) extractDouble(json, key); }
    private long extractLong(String json, String key) { return (long) extractDouble(json, key); }
}
