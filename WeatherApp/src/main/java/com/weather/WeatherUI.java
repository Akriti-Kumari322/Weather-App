package com.weather;

import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;
import java.text.SimpleDateFormat;
import java.util.Date;
import javax.swing.*;
import javax.swing.border.*;

public class WeatherUI extends JFrame {

    // ── Colors ─────────────────────────────────────────────────────────────
    private static final Color BG_TOP       = new Color(10, 25, 60);
    private static final Color BG_BOTTOM    = new Color(20, 80, 140);
    private static final Color CARD_BG      = new Color(255, 255, 255, 35);
    private static final Color ACCENT       = new Color(100, 210, 255);
    private static final Color TEXT_PRIMARY = Color.WHITE;
    private static final Color TEXT_MUTED   = new Color(180, 220, 255);
    private static final Color ERROR_COLOR  = new Color(255, 100, 100);

    // ── Components ─────────────────────────────────────────────────────────
    private JTextField searchField;
    private JButton searchBtn;
    private JLabel iconLabel, tempLabel, cityLabel, descLabel;
    private JLabel feelsLabel, humidLabel, windLabel, pressLabel;
    private JLabel visLabel, cloudLabel, sunriseLabel, sunsetLabel;
    private JLabel minMaxLabel;
    private JPanel resultPanel;
    private JLabel statusLabel;

    private final WeatherService weatherService = new WeatherService();

    public WeatherUI() {
        setTitle("Weather App");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(520, 680);
        setLocationRelativeTo(null);
        setResizable(false);
        setUndecorated(false);
        buildUI();
    }

    // ── Build UI ───────────────────────────────────────────────────────────
    private void buildUI() {
        JPanel root = new GradientPanel();
        root.setLayout(new BorderLayout(0, 0));
        root.setBorder(new EmptyBorder(24, 24, 24, 24));
        setContentPane(root);

        root.add(buildHeader(), BorderLayout.NORTH);
        root.add(buildResultPanel(), BorderLayout.CENTER);
        root.add(buildFooter(), BorderLayout.SOUTH);
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout(10, 0));
        header.setOpaque(false);
        header.setBorder(new EmptyBorder(0, 0, 20, 0));

        JLabel title = new JLabel("☁  Weather");
        title.setFont(new Font("SansSerif", Font.BOLD, 22));
        title.setForeground(ACCENT);

        JPanel searchRow = new JPanel(new BorderLayout(8, 0));
        searchRow.setOpaque(false);

        searchField = new RoundTextField("Enter city name...");
        searchField.setFont(new Font("SansSerif", Font.PLAIN, 15));
        searchField.setForeground(Color.BLACK);
        searchField.setBackground(Color.WHITE);
        searchField.setBorder(BorderFactory.createCompoundBorder(
                new RoundBorder(ACCENT, 20), new EmptyBorder(8, 16, 8, 16)));
        searchField.setCaretColor(Color.BLACK);
        searchField.addActionListener(e -> performSearch());

        searchBtn = new JButton("Search");
        searchBtn.setFont(new Font("SansSerif", Font.BOLD, 13));
        searchBtn.setBackground(ACCENT);
        searchBtn.setForeground(BG_TOP);
        searchBtn.setBorderPainted(false);
        searchBtn.setFocusPainted(false);
        searchBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        searchBtn.setBorder(new EmptyBorder(8, 18, 8, 18));
        searchBtn.addActionListener(e -> performSearch());
        styleButtonHover(searchBtn);

        searchRow.add(searchField, BorderLayout.CENTER);
        searchRow.add(searchBtn, BorderLayout.EAST);

        header.add(title, BorderLayout.NORTH);
        header.add(searchRow, BorderLayout.CENTER);

        statusLabel = new JLabel(" ");
        statusLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        statusLabel.setForeground(ERROR_COLOR);
        statusLabel.setBorder(new EmptyBorder(4, 0, 0, 0));
        header.add(statusLabel, BorderLayout.SOUTH);

        return header;
    }

    private JPanel buildResultPanel() {
        resultPanel = new JPanel();
        resultPanel.setOpaque(false);
        resultPanel.setLayout(new BoxLayout(resultPanel, BoxLayout.Y_AXIS));

        // ── Main card ──────────────────────────────────────────────────────
        JPanel mainCard = new GlassCard();
        mainCard.setLayout(new BorderLayout(10, 10));
        mainCard.setBorder(new EmptyBorder(20, 20, 20, 20));

        iconLabel = new JLabel("", SwingConstants.CENTER);
        iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 64));
        iconLabel.setText("🌤");
        iconLabel.setForeground(TEXT_PRIMARY);

        JPanel cityTemp = new JPanel(new GridLayout(4, 1, 0, 4));
        cityTemp.setOpaque(false);

        cityLabel = new JLabel("-- , --");
        cityLabel.setFont(new Font("SansSerif", Font.BOLD, 22));
        cityLabel.setForeground(TEXT_PRIMARY);

        tempLabel = new JLabel("--°C");
        tempLabel.setFont(new Font("SansSerif", Font.BOLD, 48));
        tempLabel.setForeground(ACCENT);

        descLabel = new JLabel("--");
        descLabel.setFont(new Font("SansSerif", Font.ITALIC, 16));
        descLabel.setForeground(TEXT_MUTED);

        minMaxLabel = new JLabel("H: --°  L: --°");
        minMaxLabel.setFont(new Font("SansSerif", Font.PLAIN, 13));
        minMaxLabel.setForeground(TEXT_MUTED);

        cityTemp.add(cityLabel);
        cityTemp.add(tempLabel);
        cityTemp.add(descLabel);
        cityTemp.add(minMaxLabel);

        mainCard.add(iconLabel, BorderLayout.WEST);
        mainCard.add(cityTemp, BorderLayout.CENTER);

        // ── Stats grid ─────────────────────────────────────────────────────
        JPanel statsGrid = new GlassCard();
        statsGrid.setLayout(new GridLayout(3, 3, 10, 10));
        statsGrid.setBorder(new EmptyBorder(16, 16, 16, 16));

        feelsLabel   = statWidget("🌡", "Feels Like", "--°C");
        humidLabel   = statWidget("💧", "Humidity",   "--%");
        windLabel    = statWidget("💨", "Wind",       "-- m/s");
        pressLabel   = statWidget("🔵", "Pressure",   "-- hPa");
        visLabel     = statWidget("👁", "Visibility", "-- km");
        cloudLabel   = statWidget("☁", "Clouds",     "--%");
        sunriseLabel = statWidget("🌅", "Sunrise",    "--:--");
        sunsetLabel  = statWidget("🌇", "Sunset",     "--:--");
        JLabel emptyLabel = new JLabel("");

        statsGrid.add(feelsLabel);
        statsGrid.add(humidLabel);
        statsGrid.add(windLabel);
        statsGrid.add(pressLabel);
        statsGrid.add(visLabel);
        statsGrid.add(cloudLabel);
        statsGrid.add(sunriseLabel);
        statsGrid.add(sunsetLabel);
        statsGrid.add(emptyLabel);

        resultPanel.add(mainCard);
        resultPanel.add(Box.createVerticalStrut(14));
        resultPanel.add(statsGrid);

        return resultPanel;
    }

    private JLabel statWidget(String icon, String title, String value) {
        JPanel card = new JPanel(new GridLayout(3, 1));
        card.setOpaque(false);

        // We embed three-line info inside a single JLabel HTML for simplicity
        JLabel lbl = new JLabel(
            "<html><center><span style='font-size:18px'>" + icon + "</span><br/>"
            + "<span style='color:#b4dcff;font-size:10px'>" + title + "</span><br/>"
            + "<span style='color:white;font-size:13px;font-weight:bold'>" + value + "</span></center></html>",
            SwingConstants.CENTER
        );
        lbl.setName(title); // used later for update
        return lbl;
    }

    private JPanel buildFooter() {
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.CENTER));
        footer.setOpaque(false);
        footer.setBorder(new EmptyBorder(14, 0, 0, 0));
        JLabel note = new JLabel("Powered by OpenWeatherMap API");
        note.setFont(new Font("SansSerif", Font.PLAIN, 11));
        note.setForeground(Color.BLACK);
        footer.add(note);
        return footer;
    }

    // ── Search logic ───────────────────────────────────────────────────────
    private void performSearch() {
        String city = searchField.getText().trim();
        if (city.isEmpty() || city.equals("Enter city name...")) {
            setStatus("Please enter a city name.", true);
            return;
        }
        setStatus("Fetching weather...", false);
        searchBtn.setEnabled(false);

        SwingWorker<WeatherData, Void> worker = new SwingWorker<>() {
            @Override
            protected WeatherData doInBackground() throws Exception {
                return weatherService.getWeatherByCity(city);
            }

            @Override
            protected void done() {
                searchBtn.setEnabled(true);
                try {
                    WeatherData data = get();
                    updateUI(data);
                    setStatus("", false);
                } catch (Exception ex) {
                    String msg = ex.getCause() != null ? ex.getCause().getMessage() : ex.getMessage();
                    setStatus(msg, true);
                }
            }
        };
        worker.execute();
    }

    private void updateUI(WeatherData d) {
        // Icon emoji mapping
        iconLabel.setText(weatherEmojiFromCode(d.getIconCode()));

        cityLabel.setText(d.getCityName() + ", " + d.getCountry());
        tempLabel.setText(String.format("%.1f°C", d.getTemperature()));
        String desc = d.getDescription();
        descLabel.setText(desc.substring(0, 1).toUpperCase() + desc.substring(1));
        minMaxLabel.setText(String.format("H: %.0f°  L: %.0f°", d.getTempMax(), d.getTempMin()));

        updateStat(feelsLabel,   "Feels Like", String.format("%.1f°C", d.getFeelsLike()));
        updateStat(humidLabel,   "Humidity",   d.getHumidity() + "%");
        updateStat(windLabel,    "Wind",       d.getWindSpeed() + " m/s");
        updateStat(pressLabel,   "Pressure",   d.getPressure() + " hPa");
        updateStat(visLabel,     "Visibility", String.format("%.1f km", d.getVisibility() / 1000.0));
        updateStat(cloudLabel,   "Clouds",     d.getCloudiness() + "%");
        updateStat(sunriseLabel, "Sunrise",    epochToTime(d.getSunrise()));
        updateStat(sunsetLabel,  "Sunset",     epochToTime(d.getSunset()));

        resultPanel.revalidate();
        resultPanel.repaint();
    }

    private void updateStat(JLabel lbl, String title, String value) {
        String icon = extractIconFromLabel(lbl);
        lbl.setText(
            "<html><center><span style='font-size:18px'>" + icon + "</span><br/>"
            + "<span style='color:#b4dcff;font-size:10px'>" + title + "</span><br/>"
            + "<span style='color:white;font-size:13px;font-weight:bold'>" + value + "</span></center></html>"
        );
    }

    private String extractIconFromLabel(JLabel lbl) {
        // Statically map title to icon
        String name = lbl.getName() == null ? "" : lbl.getName();
        return switch (name) {
            case "Feels Like" -> "🌡";
            case "Humidity"   -> "💧";
            case "Wind"       -> "💨";
            case "Pressure"   -> "🔵";
            case "Visibility" -> "👁";
            case "Clouds"     -> "☁";
            case "Sunrise"    -> "🌅";
            case "Sunset"     -> "🌇";
            default           -> "📊";
        };
    }

    private String epochToTime(long epoch) {
        SimpleDateFormat sdf = new SimpleDateFormat("hh:mm a");
        return sdf.format(new Date(epoch * 1000));
    }

    private String weatherEmojiFromCode(String code) {
        if (code == null) return "🌤";
        return switch (code.substring(0, Math.min(2, code.length()))) {
            case "01" -> "☀️";
            case "02" -> "🌤";
            case "03" -> "🌥";
            case "04" -> "☁";
            case "09" -> "🌧";
            case "10" -> "🌦";
            case "11" -> "⛈";
            case "13" -> "❄️";
            case "50" -> "🌫";
            default   -> "🌤";
        };
    }

    private void setStatus(String msg, boolean isError) {
        statusLabel.setText(msg.isEmpty() ? " " : msg);
        statusLabel.setForeground(isError ? ERROR_COLOR : TEXT_MUTED);
    }

    // ── Hover effect helper ────────────────────────────────────────────────
    private void styleButtonHover(JButton btn) {
        Color normal = btn.getBackground();
        Color hover  = normal.brighter();
        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { btn.setBackground(hover); }
            public void mouseExited(MouseEvent e)  { btn.setBackground(normal); }
        });
    }

    // ── Inner helper classes ───────────────────────────────────────────────
    class GradientPanel extends JPanel {
        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            GradientPaint gp = new GradientPaint(0, 0, BG_TOP, 0, getHeight(), BG_BOTTOM);
            g2.setPaint(gp);
            g2.fillRect(0, 0, getWidth(), getHeight());
            g2.dispose();
        }
    }

    class GlassCard extends JPanel {
        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(CARD_BG);
            g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 20, 20));
            g2.setColor(new Color(255, 255, 255, 50));
            g2.setStroke(new BasicStroke(1f));
            g2.draw(new RoundRectangle2D.Float(0, 0, getWidth() - 1, getHeight() - 1, 20, 20));
            g2.dispose();
        }
    }

    class RoundTextField extends JTextField {
        public RoundTextField(String placeholder) {
            setText(placeholder);
            setForeground(new Color(180, 200, 220));
            addFocusListener(new FocusAdapter() {
                public void focusGained(FocusEvent e) {
                    if (getText().equals(placeholder)) { setText(""); setForeground(Color.BLACK); }
                }
                public void focusLost(FocusEvent e) {
                    if (getText().isEmpty()) { setText(placeholder); setForeground(new Color(180, 200, 220)); }
                }
            });
        }
        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(getBackground());
            g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 20, 20));
            g2.dispose();
            super.paintComponent(g);
        }
    }

    static class RoundBorder extends AbstractBorder {
        private final Color color;
        private final int radius;
        RoundBorder(Color color, int radius) { this.color = color; this.radius = radius; }
        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int w, int h) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.draw(new RoundRectangle2D.Float(x, y, w - 1, h - 1, radius, radius));
            g2.dispose();
        }
        @Override
        public Insets getBorderInsets(Component c) { return new Insets(4, 4, 4, 4); }
    }
}
