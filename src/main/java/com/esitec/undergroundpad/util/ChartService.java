package com.esitec.undergroundpad.util;

import com.esitec.undergroundpad.dao.DatabaseManager;
import javafx.embed.swing.SwingFXUtils;
import javafx.scene.image.ImageView;
import javafx.scene.image.WritableImage;
import org.jfree.chart.*;
import org.jfree.chart.axis.*;
import org.jfree.chart.plot.*;
import org.jfree.chart.renderer.category.BarRenderer;
import org.jfree.chart.renderer.xy.XYLineAndShapeRenderer;
import org.jfree.data.category.DefaultCategoryDataset;
import org.jfree.data.general.DefaultPieDataset;
import org.jfree.data.time.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.sql.*;
import java.time.LocalDate;

public class ChartService {

    private static final Color BG        = new Color(10, 14, 26);
    private static final Color CARD_BG   = new Color(17, 24, 39);
    private static final Color BLUE      = new Color(59, 130, 246);
    private static final Color INDIGO    = new Color(99, 102, 241);
    private static final Color GREEN     = new Color(16, 185, 129);
    private static final Color YELLOW    = new Color(234, 179, 8);
    private static final Color RED       = new Color(239, 68, 68);
    private static final Color TEXT      = new Color(226, 232, 240);
    private static final Color MUTED     = new Color(100, 116, 139);

    /**
     * Camembert — Répartition des statuts de séances
     */
    public static ImageView createPieChart(int width, int height) {
        DefaultPieDataset<String> dataset = new DefaultPieDataset<>();
        String sql = "SELECT statut, COUNT(*) as n FROM seances GROUP BY statut";
        try (PreparedStatement ps =
                DatabaseManager.getInstance().getConnection().prepareStatement(sql)) {
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                dataset.setValue(rs.getString("statut"), rs.getInt("n"));
            }
        } catch (SQLException e) { e.printStackTrace(); }

        JFreeChart chart = ChartFactory.createPieChart(
            "Répartition des séances", dataset, true, true, false);

        // Style dark
        chart.setBackgroundPaint(CARD_BG);
        chart.getTitle().setPaint(TEXT);
        chart.getTitle().setFont(new Font("Arial", Font.BOLD, 14));

        PiePlot<?> plot = (PiePlot<?>) chart.getPlot();
        plot.setBackgroundPaint(CARD_BG);
        plot.setOutlinePaint(new Color(30, 41, 59));
        plot.setSectionPaint("VALIDEE",   GREEN);
        plot.setSectionPaint("EN_ATTENTE", YELLOW);
        plot.setSectionPaint("REJETEE",   RED);
        plot.setLabelBackgroundPaint(new Color(17, 24, 39));
        plot.setLabelPaint(TEXT);
        plot.setLabelFont(new Font("Arial", Font.PLAIN, 11));
        plot.setShadowPaint(null);

        chart.getLegend().setBackgroundPaint(CARD_BG);
        chart.getLegend().setItemPaint(TEXT);

        return toImageView(chart, width, height);
    }

    /**
     * Barres — Progression par matière (heures effectuées vs volume total)
     */
    public static ImageView createBarChart(int width, int height) {
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        String sql = """
            SELECT c.matiere,
                   c.volume_horaire_total,
                   COALESCE(SUM(s.duree)/60.0, 0) as heures_effectuees
            FROM cours c
            LEFT JOIN seances s ON s.cours_id = c.id AND s.statut = 'VALIDEE'
            GROUP BY c.id, c.matiere, c.volume_horaire_total
        """;
        try (PreparedStatement ps =
                DatabaseManager.getInstance().getConnection().prepareStatement(sql)) {
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                String matiere = rs.getString("matiere");
                double total   = rs.getDouble("volume_horaire_total");
                double effectu = rs.getDouble("heures_effectuees");
                dataset.addValue(effectu, "Effectuées (h)", matiere);
                dataset.addValue(Math.max(0, total - effectu), "Restantes (h)", matiere);
            }
        } catch (SQLException e) { e.printStackTrace(); }

        JFreeChart chart = ChartFactory.createStackedBarChart(
            "Progression par matière", "Matière", "Heures",
            dataset, PlotOrientation.VERTICAL, true, true, false);

        chart.setBackgroundPaint(CARD_BG);
        chart.getTitle().setPaint(TEXT);
        chart.getTitle().setFont(new Font("Arial", Font.BOLD, 14));

        CategoryPlot plot = chart.getCategoryPlot();
        plot.setBackgroundPaint(CARD_BG);
        plot.setRangeGridlinePaint(new Color(30, 41, 59));
        plot.setOutlinePaint(null);
        plot.getDomainAxis().setTickLabelPaint(TEXT);
        plot.getDomainAxis().setLabelPaint(MUTED);
        plot.getDomainAxis().setTickLabelFont(new Font("Arial", Font.PLAIN, 10));
        plot.getRangeAxis().setTickLabelPaint(TEXT);
        plot.getRangeAxis().setLabelPaint(MUTED);

        BarRenderer renderer = (BarRenderer) plot.getRenderer();
        renderer.setSeriesPaint(0, BLUE);
        renderer.setSeriesPaint(1, new Color(30, 41, 59));
        renderer.setDrawBarOutline(false);
        renderer.setMaximumBarWidth(0.3);
        renderer.setItemMargin(0.05);

        chart.getLegend().setBackgroundPaint(CARD_BG);
        chart.getLegend().setItemPaint(TEXT);

        return toImageView(chart, width, height);
    }

    /**
     * Courbe — Évolution des séances par semaine
     */
    public static ImageView createLineChart(int width, int height) {
        TimeSeries series = new TimeSeries("Séances par semaine");
        String sql = """
            SELECT YEARWEEK(date_seance, 1) as semaine,
                   MIN(date_seance) as debut,
                   COUNT(*) as nb
            FROM seances
            GROUP BY YEARWEEK(date_seance, 1)
            ORDER BY semaine
            LIMIT 12
        """;
        try (PreparedStatement ps =
                DatabaseManager.getInstance().getConnection().prepareStatement(sql)) {
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                LocalDate date = rs.getDate("debut").toLocalDate();
                Week week = new Week(
                    java.util.Date.from(date.atStartOfDay(
                        java.time.ZoneId.systemDefault()).toInstant()));
                series.addOrUpdate(week, rs.getInt("nb"));
            }
        } catch (SQLException e) { e.printStackTrace(); }

        TimeSeriesCollection dataset = new TimeSeriesCollection(series);
        JFreeChart chart = ChartFactory.createTimeSeriesChart(
            "Évolution des séances", "Semaine", "Nombre",
            dataset, false, true, false);

        chart.setBackgroundPaint(CARD_BG);
        chart.getTitle().setPaint(TEXT);
        chart.getTitle().setFont(new Font("Arial", Font.BOLD, 14));

        XYPlot plot = chart.getXYPlot();
        plot.setBackgroundPaint(CARD_BG);
        plot.setRangeGridlinePaint(new Color(30, 41, 59));
        plot.setDomainGridlinePaint(new Color(30, 41, 59));
        plot.setOutlinePaint(null);
        plot.getDomainAxis().setTickLabelPaint(TEXT);
        plot.getDomainAxis().setLabelPaint(MUTED);
        plot.getRangeAxis().setTickLabelPaint(TEXT);
        plot.getRangeAxis().setLabelPaint(MUTED);
        ((DateAxis) plot.getDomainAxis())
            .setDateFormatOverride(new java.text.SimpleDateFormat("dd/MM"));

        XYLineAndShapeRenderer renderer = new XYLineAndShapeRenderer();
        renderer.setSeriesPaint(0, BLUE);
        renderer.setSeriesStroke(0, new BasicStroke(2.5f));
        renderer.setSeriesShapesVisible(0, true);
        renderer.setSeriesShape(0, new java.awt.geom.Ellipse2D.Double(-4, -4, 8, 8));
        renderer.setSeriesFillPaint(0, BLUE);
        plot.setRenderer(renderer);

        return toImageView(chart, width, height);
    }

    private static ImageView toImageView(JFreeChart chart, int w, int h) {
        BufferedImage img = chart.createBufferedImage(w, h);
        WritableImage fxImg = SwingFXUtils.toFXImage(img, null);
        ImageView iv = new ImageView(fxImg);
        iv.setFitWidth(w);
        iv.setFitHeight(h);
        iv.setPreserveRatio(true);
        return iv;
    }
}
