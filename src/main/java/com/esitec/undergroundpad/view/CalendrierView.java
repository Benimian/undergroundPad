package com.esitec.undergroundpad.view;

import com.esitec.undergroundpad.dao.DatabaseManager;
import javafx.animation.*;
import javafx.geometry.*;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.*;
import javafx.scene.text.*;
import javafx.util.Duration;
import java.sql.*;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class CalendrierView {

    private YearMonth currentMonth;
    private int enseignantId;
    private Map<LocalDate, List<SeanceInfo>> seancesMap = new HashMap<>();
    private VBox calendarContainer = new VBox();
    private Label monthLabel = new Label();

    record SeanceInfo(String matiere, String statut, String classe) {}

    private static final Map<String, String> COLORS = new LinkedHashMap<>();
    static {
        COLORS.put("Algorithmique",      "#3B82F6");
        COLORS.put("Programmation Java", "#8B5CF6");
        COLORS.put("Base de Donnees",    "#10B981");
        COLORS.put("Reseaux",            "#F59E0B");
        COLORS.put("default",            "#64748B");
    }

    public CalendrierView(int enseignantId) {
        this.enseignantId = enseignantId;
        this.currentMonth = YearMonth.now();
        loadSeances();
    }

    private void loadSeances() {
        seancesMap.clear();
        String sql;
        if (enseignantId > 0) {
            sql = """
                SELECT s.date_seance, c.matiere, s.statut, cl.nom as classe
                FROM seances s
                JOIN cours c ON s.cours_id = c.id
                JOIN classes cl ON c.classe_id = cl.id
                WHERE c.enseignant_id = ?
                AND YEAR(s.date_seance) = ? AND MONTH(s.date_seance) = ?
            """;
        } else {
            sql = """
                SELECT s.date_seance, c.matiere, s.statut, cl.nom as classe
                FROM seances s
                JOIN cours c ON s.cours_id = c.id
                JOIN classes cl ON c.classe_id = cl.id
                WHERE YEAR(s.date_seance) = ? AND MONTH(s.date_seance) = ?
            """;
        }
        try (PreparedStatement ps =
                DatabaseManager.getInstance().getConnection().prepareStatement(sql)) {
            if (enseignantId > 0) {
                ps.setInt(1, enseignantId);
                ps.setInt(2, currentMonth.getYear());
                ps.setInt(3, currentMonth.getMonthValue());
            } else {
                ps.setInt(1, currentMonth.getYear());
                ps.setInt(2, currentMonth.getMonthValue());
            }
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                LocalDate date = rs.getDate("date_seance").toLocalDate();
                seancesMap.computeIfAbsent(date, k -> new ArrayList<>())
                    .add(new SeanceInfo(
                        rs.getString("matiere"),
                        rs.getString("statut"),
                        rs.getString("classe")));
            }
        } catch (SQLException e) { e.printStackTrace(); }
    }

    public VBox build() {
        VBox root = new VBox(0);
        root.setStyle("-fx-background-color: #0A0E1A;");
        root.setPrefWidth(Double.MAX_VALUE);

        root.getChildren().add(buildHeader());

        calendarContainer.setPadding(new Insets(0, 24, 24, 24));
        refreshCalendar();
        root.getChildren().add(calendarContainer);

        return root;
    }

    private void refreshCalendar() {
        calendarContainer.getChildren().clear();
        calendarContainer.getChildren().add(buildGrid());
    }

    private VBox buildHeader() {
        VBox header = new VBox(16);
        header.setPadding(new Insets(28, 24, 16, 24));
        header.setStyle("-fx-background-color: #0A0E1A;");

        // Titre
        HBox titleRow = new HBox(16);
        titleRow.setAlignment(Pos.CENTER_LEFT);

        Text title = new Text("📅  Calendrier des séances");
        title.setFont(Font.font("SF Pro Display", FontWeight.BOLD, 24));
        title.setFill(Color.web("#F1F5F9"));

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        // Boutons navigation
        Button prevBtn  = navBtn("◀");
        Button nextBtn  = navBtn("▶");
        Button todayBtn = new Button("Aujourd'hui");
        todayBtn.setStyle(
            "-fx-background-color: rgba(59,130,246,0.15);" +
            "-fx-text-fill: #60A5FA; -fx-background-radius: 8px;" +
            "-fx-border-color: rgba(59,130,246,0.3);" +
            "-fx-border-radius: 8px; -fx-font-size: 12px;" +
            "-fx-padding: 6px 14px; -fx-cursor: hand;"
        );

        updateMonthLabel();
        monthLabel.setStyle(
            "-fx-text-fill: #F1F5F9; -fx-font-size: 16px; -fx-font-weight: bold;" +
            "-fx-min-width: 160px; -fx-alignment: CENTER;"
        );

        prevBtn.setOnAction(e -> {
            currentMonth = currentMonth.minusMonths(1);
            loadSeances(); updateMonthLabel(); refreshCalendar();
        });
        nextBtn.setOnAction(e -> {
            currentMonth = currentMonth.plusMonths(1);
            loadSeances(); updateMonthLabel(); refreshCalendar();
        });
        todayBtn.setOnAction(e -> {
            currentMonth = YearMonth.now();
            loadSeances(); updateMonthLabel(); refreshCalendar();
        });

        titleRow.getChildren().addAll(
            title, spacer, prevBtn, monthLabel, nextBtn, todayBtn);

        // Légende
        HBox legend = new HBox(16);
        legend.setAlignment(Pos.CENTER_LEFT);
        COLORS.forEach((matiere, color) -> {
            if (matiere.equals("default")) return;
            HBox item = new HBox(6);
            item.setAlignment(Pos.CENTER_LEFT);
            Circle dot = new Circle(5, Color.web(color));
            Label lbl = new Label(matiere);
            lbl.setStyle("-fx-text-fill: #94A3B8; -fx-font-size: 11px;");
            item.getChildren().addAll(dot, lbl);
            legend.getChildren().add(item);
        });

        // Stats du mois
        long totalSeances = seancesMap.values().stream()
            .mapToLong(List::size).sum();
        long validees = seancesMap.values().stream()
            .flatMap(List::stream)
            .filter(s -> "VALIDEE".equals(s.statut())).count();

        HBox statsRow = new HBox(12);
        statsRow.setAlignment(Pos.CENTER_LEFT);
        statsRow.getChildren().addAll(
            statPill("📖 " + totalSeances + " séances", "#3B82F6"),
            statPill("✅ " + validees + " validées", "#10B981"),
            statPill("⏳ " + (totalSeances - validees) + " restantes", "#EAB308")
        );

        header.getChildren().addAll(titleRow, legend, statsRow);
        return header;
    }

    private GridPane buildGrid() {
        GridPane grid = new GridPane();
        grid.setHgap(8);
        grid.setVgap(8);

        for (int i = 0; i < 7; i++) {
            ColumnConstraints cc = new ColumnConstraints();
            cc.setPercentWidth(100.0 / 7);
            cc.setFillWidth(true);
            grid.getColumnConstraints().add(cc);
        }

        // En-têtes jours
        String[] jours = {"Lun", "Mar", "Mer", "Jeu", "Ven", "Sam", "Dim"};
        for (int i = 0; i < 7; i++) {
            Label lbl = new Label(jours[i]);
            lbl.setMaxWidth(Double.MAX_VALUE);
            lbl.setAlignment(Pos.CENTER);
            boolean isWeekend = (i >= 5);
            lbl.setStyle(
                "-fx-text-fill: " + (isWeekend ? "#EF4444" : "#64748B") + ";" +
                "-fx-font-size: 11px; -fx-font-weight: bold; -fx-padding: 8px;"
            );
            grid.add(lbl, i, 0);
        }

        LocalDate firstDay = currentMonth.atDay(1);
        int startCol = firstDay.getDayOfWeek().getValue() - 1;
        int daysInMonth = currentMonth.lengthOfMonth();
        LocalDate today = LocalDate.now();

        int row = 1, col = startCol;
        for (int day = 1; day <= daysInMonth; day++) {
            LocalDate date = currentMonth.atDay(day);
            List<SeanceInfo> seances = seancesMap.getOrDefault(date, new ArrayList<>());
            VBox cell = buildDayCell(date, seances, date.equals(today));

            // Animation d'apparition décalée
            cell.setOpacity(0);
            cell.setTranslateY(10);
            FadeTransition ft = new FadeTransition(Duration.millis(250), cell);
            ft.setToValue(1);
            ft.setDelay(Duration.millis(day * 20));
            TranslateTransition tt = new TranslateTransition(Duration.millis(250), cell);
            tt.setToY(0);
            tt.setDelay(Duration.millis(day * 20));
            ft.play(); tt.play();

            grid.add(cell, col, row);
            col++;
            if (col == 7) { col = 0; row++; }
        }

        return grid;
    }

    private VBox buildDayCell(LocalDate date,
            List<SeanceInfo> seances, boolean isToday) {
        VBox cell = new VBox(4);
        cell.setPadding(new Insets(8));
        cell.setMinHeight(95);
        cell.setMaxWidth(Double.MAX_VALUE);

        boolean isWeekend = date.getDayOfWeek().getValue() >= 6;
        String bgColor = isToday
            ? "rgba(59,130,246,0.10)"
            : isWeekend ? "rgba(239,68,68,0.04)" : "#111827";
        String borderColor = isToday ? "#3B82F6"
            : isWeekend ? "rgba(239,68,68,0.2)" : "#1E293B";
        int borderWidth = isToday ? 2 : 1;

        cell.setStyle(
            "-fx-background-color: " + bgColor + ";" +
            "-fx-background-radius: 10px;" +
            "-fx-border-color: " + borderColor + ";" +
            "-fx-border-radius: 10px;" +
            "-fx-border-width: " + borderWidth + "px;"
        );

        // Numéro du jour
        HBox dayHeader = new HBox();
        dayHeader.setAlignment(Pos.CENTER_RIGHT);
        Label dayNum = new Label(String.valueOf(date.getDayOfMonth()));
        if (isToday) {
            dayNum.setStyle(
                "-fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 12px;" +
                "-fx-background-color: #3B82F6; -fx-background-radius: 50%;" +
                "-fx-padding: 2px 7px; -fx-min-width: 24px; -fx-alignment: CENTER;"
            );
        } else {
            dayNum.setStyle(
                "-fx-text-fill: " + (isWeekend ? "#EF4444" : "#94A3B8") + ";" +
                "-fx-font-size: 12px;"
            );
        }
        dayHeader.getChildren().add(dayNum);
        cell.getChildren().add(dayHeader);

        // Séances (max 3)
        int shown = 0;
        for (SeanceInfo s : seances) {
            if (shown >= 3) break;
            String color = COLORS.getOrDefault(s.matiere(), COLORS.get("default"));
            String dot = switch (s.statut()) {
                case "VALIDEE"    -> "✓ ";
                case "REJETEE"    -> "✗ ";
                default           -> "● ";
            };
            Label pill = new Label(dot + truncate(s.matiere(), 11));
            pill.setMaxWidth(Double.MAX_VALUE);
            pill.setStyle(
                "-fx-background-color: " + color + "18;" +
                "-fx-text-fill: " + color + ";" +
                "-fx-background-radius: 4px;" +
                "-fx-padding: 2px 5px;" +
                "-fx-font-size: 10px;"
            );
            Tooltip tp = new Tooltip(
                s.matiere() + "\n" + s.classe() + "\n" + s.statut());
            tp.setStyle(
                "-fx-background-color: #0D1117;" +
                "-fx-text-fill: #E2E8F0; -fx-font-size: 11px;" +
                "-fx-border-color: #1E293B;"
            );
            Tooltip.install(pill, tp);
            cell.getChildren().add(pill);
            shown++;
        }

        if (seances.size() > 3) {
            Label more = new Label("+" + (seances.size()-3) + " autres");
            more.setStyle("-fx-text-fill: #475569; -fx-font-size: 9px;");
            cell.getChildren().add(more);
        }

        // Hover
        String finalBg = bgColor;
        String finalBorder = borderColor;
        cell.setOnMouseEntered(e -> cell.setStyle(
            "-fx-background-color: #1A2235;" +
            "-fx-background-radius: 10px;" +
            "-fx-border-color: #3B82F6;" +
            "-fx-border-radius: 10px; -fx-border-width: 1px;" +
            "-fx-effect: dropshadow(gaussian,rgba(59,130,246,0.25),10,0,0,2);" +
            "-fx-cursor: hand;"
        ));
        cell.setOnMouseExited(e -> cell.setStyle(
            "-fx-background-color: " + finalBg + ";" +
            "-fx-background-radius: 10px;" +
            "-fx-border-color: " + finalBorder + ";" +
            "-fx-border-radius: 10px;" +
            "-fx-border-width: " + borderWidth + "px;"
        ));

        return cell;
    }

    private void updateMonthLabel() {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern(
            "MMMM yyyy", java.util.Locale.FRENCH);
        String txt = currentMonth.format(fmt);
        monthLabel.setText(txt.substring(0,1).toUpperCase() + txt.substring(1));
    }

    private Button navBtn(String text) {
        Button btn = new Button(text);
        btn.setStyle(
            "-fx-background-color: #161B2C; -fx-text-fill: #94A3B8;" +
            "-fx-background-radius: 8px; -fx-border-color: #1E293B;" +
            "-fx-border-radius: 8px; -fx-padding: 6px 12px;" +
            "-fx-cursor: hand; -fx-font-size: 13px;"
        );
        btn.setOnMouseEntered(e -> btn.setStyle(
            "-fx-background-color: #1E293B; -fx-text-fill: #3B82F6;" +
            "-fx-background-radius: 8px; -fx-border-color: #3B82F6;" +
            "-fx-border-radius: 8px; -fx-padding: 6px 12px; -fx-cursor: hand;"
        ));
        btn.setOnMouseExited(e -> btn.setStyle(
            "-fx-background-color: #161B2C; -fx-text-fill: #94A3B8;" +
            "-fx-background-radius: 8px; -fx-border-color: #1E293B;" +
            "-fx-border-radius: 8px; -fx-padding: 6px 12px; -fx-cursor: hand;"
        ));
        return btn;
    }

    private Label statPill(String text, String color) {
        Label lbl = new Label(text);
        lbl.setStyle(
            "-fx-background-color: " + color + "15;" +
            "-fx-text-fill: " + color + ";" +
            "-fx-background-radius: 20px;" +
            "-fx-border-color: " + color + "30;" +
            "-fx-border-radius: 20px; -fx-border-width: 1px;" +
            "-fx-padding: 4px 12px; -fx-font-size: 11px; -fx-font-weight: bold;"
        );
        return lbl;
    }

    private String truncate(String s, int max) {
        return s != null && s.length() > max ? s.substring(0, max) + "…" : s;
    }
}
