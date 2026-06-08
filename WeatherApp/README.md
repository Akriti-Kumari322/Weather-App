# ☁ Java Weather App

A beautiful desktop weather application built with Java Swing and OpenWeatherMap API.

---

## Features
- 🔍 Search weather by city name
- 🌡 Temperature, Feels Like, Min/Max
- 💧 Humidity, Wind Speed, Pressure
- 👁 Visibility, Cloudiness
- 🌅 Sunrise & Sunset times
- 🎨 Glassmorphism UI with gradient background

---

## Prerequisites
- Java 17+ (JDK)
- VS Code with **Extension Pack for Java** installed
  - Install from VS Code Extensions: `vscjava.vscode-java-pack`

---

## Setup

### 1. Get a Free API Key
1. Visit https://openweathermap.org/api
2. Sign up for a free account
3. Go to **API Keys** tab and copy your key
4. Open `src/main/java/com/weather/WeatherService.java`
5. Replace `YOUR_API_KEY_HERE` with your actual key:
   ```java
   private static final String API_KEY = "your_actual_key_here";
   ```
   > Note: New API keys may take up to 2 hours to activate after registration.

### 2. Open in VS Code
```bash
code WeatherApp
```

### 3. Run the App
- Press **F5** (Run & Debug), OR
- Click **Run Java** button at top-right, OR
- Terminal: `javac -d bin src/main/java/com/weather/*.java && java -cp bin com.weather.WeatherApp`

---

## Project Structure
```
WeatherApp/
├── .vscode/
│   ├── launch.json      # Run config
│   └── settings.json    # Java source paths
├── src/main/java/com/weather/
│   ├── WeatherApp.java  # Entry point
│   ├── WeatherData.java # Data model
│   ├── WeatherService.java # API + JSON parsing
│   └── WeatherUI.java   # Swing UI
└── README.md
```

---

## Compile & Run Manually
```bash
# Create output dir
mkdir -p bin

# Compile all Java files
javac -d bin src/main/java/com/weather/*.java

# Run
java -cp bin com.weather.WeatherApp
```
