package com.weather;

import javax.swing.SwingUtilities;

public class WeatherApp {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            WeatherUI ui = new WeatherUI();
            ui.setVisible(true);
        });
    }
}
