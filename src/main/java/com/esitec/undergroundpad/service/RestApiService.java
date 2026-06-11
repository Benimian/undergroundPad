package com.esitec.undergroundpad.service;

import com.esitec.undergroundpad.dao.*;
import com.esitec.undergroundpad.model.*;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import spark.Spark;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.Map;

/**
 * Mini API REST — accessible depuis navigateur.
 * URL: http://localhost:4567
 * Endpoints:
 *   GET  /api/seances         — Liste toutes les séances
 *   GET  /api/seances/:id     — Détail d'une séance
 *   GET  /api/cours           — Liste tous les cours
 *   GET  /api/stats           — Statistiques globales
 *   GET  /api/progression     — Progression par cours
 */
public class RestApiService {

    private static final int PORT = 4567;
    private static boolean running = false;
    private static final Gson GSON = new GsonBuilder()
        .registerTypeAdapter(LocalDate.class,
            (com.google.gson.JsonSerializer<LocalDate>) (src, t, ctx) ->
                new com.google.gson.JsonPrimitive(src.toString()))
        .registerTypeAdapter(LocalTime.class,
            (com.google.gson.JsonSerializer<LocalTime>) (src, t, ctx) ->
                new com.google.gson.JsonPrimitive(src.toString()))
        .setPrettyPrinting()
        .create();

    public static void start() {
        if (running) return;
        running = true;

        Spark.port(PORT);

        // CORS
        Spark.before((req, res) -> {
            res.header("Access-Control-Allow-Origin", "*");
            res.header("Access-Control-Allow-Methods", "GET,POST,OPTIONS");
            res.header("Access-Control-Allow-Headers", "Content-Type");
            res.type("application/json");
        });

        // ── STATS GLOBALES
        Spark.get("/api/stats", (req, res) -> {
            SeanceDAO sdao = new SeanceDAO();
            CoursDAO cdao = new CoursDAO();
            UtilisateurDAO udao = new UtilisateurDAO();
            Map<String, Object> stats = new HashMap<>();
            stats.put("total_seances", sdao.countTotal());
            stats.put("seances_validees", sdao.countByStatut("VALIDEE"));
            stats.put("seances_attente", sdao.countByStatut("EN_ATTENTE"));
            stats.put("seances_rejetees", sdao.countByStatut("REJETEE"));
            stats.put("total_cours", cdao.countTotal());
            stats.put("total_enseignants",
                udao.countByRole(Role.ENSEIGNANT));
            return GSON.toJson(stats);
        });

        // ── SÉANCES
        Spark.get("/api/seances", (req, res) ->
            GSON.toJson(new SeanceDAO().findByEnseignant(0)));

        // ── COURS
        Spark.get("/api/cours", (req, res) ->
            GSON.toJson(new CoursDAO().findAll()));

        // ── DASHBOARD HTML
        Spark.get("/", (req, res) -> {
            res.type("text/html");
            return buildDashboardHtml();
        });

        System.out.println("🌐 API REST démarrée sur http://localhost:" + PORT);
    }

    public static void stop() {
        if (running) {
            Spark.stop();
            running = false;
            System.out.println("🔴 API REST arrêtée");
        }
    }

    public static boolean isRunning() { return running; }

    private static String buildDashboardHtml() {
        SeanceDAO sdao = new SeanceDAO();
        int total = sdao.countTotal();
        int validees = sdao.countByStatut("VALIDEE");
        int attente = sdao.countByStatut("EN_ATTENTE");
        int rejetees = sdao.countByStatut("REJETEE");

        return """
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>undergroundPad — Dashboard Web</title>
    <style>
        * { margin:0; padding:0; box-sizing:border-box; }
        body {
            font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', sans-serif;
            background: #0A0E1A; color: #E2E8F0; min-height: 100vh;
        }
        .header {
            background: linear-gradient(135deg, #0D1117, #111827);
            border-bottom: 1px solid #1E293B;
            padding: 20px 32px;
            display: flex; align-items: center; gap: 12px;
        }
        .logo-icon {
            width: 28px; height: 34px;
            background: #3B82F6; border-radius: 4px;
        }
        .logo-text {
            font-size: 20px; font-weight: 700; color: white;
        }
        .badge {
            background: rgba(59,130,246,0.15);
            color: #60A5FA; font-size: 11px; font-weight: 600;
            padding: 3px 10px; border-radius: 20px;
            border: 1px solid rgba(59,130,246,0.3);
        }
        .container { padding: 32px; max-width: 1200px; margin: 0 auto; }
        h1 { font-size: 28px; font-weight: 700; color: #F1F5F9; margin-bottom: 8px; }
        .subtitle { color: #64748B; font-size: 14px; margin-bottom: 32px; }
        .stats-grid {
            display: grid; grid-template-columns: repeat(4, 1fr); gap: 16px;
            margin-bottom: 32px;
        }
        .stat-card {
            background: #111827; border: 1px solid #1E293B;
            border-radius: 14px; padding: 20px;
            transition: transform 0.2s, border-color 0.2s;
        }
        .stat-card:hover {
            transform: translateY(-2px); border-color: #3B82F6;
        }
        .stat-icon { font-size: 24px; margin-bottom: 12px; }
        .stat-value {
            font-size: 36px; font-weight: 700; color: var(--color);
            margin-bottom: 4px;
        }
        .stat-label { font-size: 12px; color: #64748B; text-transform: uppercase; }
        .api-section {
            background: #111827; border: 1px solid #1E293B;
            border-radius: 14px; padding: 24px; margin-bottom: 16px;
        }
        .api-title { font-size: 16px; font-weight: 600; margin-bottom: 16px; }
        .endpoint {
            display: flex; align-items: center; gap: 12px;
            padding: 10px 14px; background: #161B2C;
            border-radius: 8px; margin-bottom: 8px; cursor: pointer;
            border: 1px solid #1E293B; transition: border-color 0.2s;
            text-decoration: none;
        }
        .endpoint:hover { border-color: #3B82F6; }
        .method {
            background: rgba(16,185,129,0.15); color: #10B981;
            font-size: 11px; font-weight: 700; padding: 2px 8px;
            border-radius: 4px; font-family: monospace;
        }
        .endpoint-url { color: #94A3B8; font-family: monospace; font-size: 13px; }
        .endpoint-desc { color: #64748B; font-size: 12px; margin-left: auto; }
        footer {
            text-align: center; padding: 24px;
            color: #475569; font-size: 12px;
            border-top: 1px solid #1E293B; margin-top: 32px;
        }
    </style>
</head>
<body>
    <div class="header">
        <div class="logo-icon"></div>
        <span class="logo-text">undergroundPad</span>
        <span class="badge">API v1.0</span>
    </div>
    <div class="container">
        <h1>Dashboard Web</h1>
        <p class="subtitle">Accès en lecture seule aux données pédagogiques</p>
        <div class="stats-grid">
            <div class="stat-card" style="--color:#3B82F6">
                <div class="stat-icon">📖</div>
                <div class="stat-value">%d</div>
                <div class="stat-label">Séances totales</div>
            </div>
            <div class="stat-card" style="--color:#10B981">
                <div class="stat-icon">✅</div>
                <div class="stat-value">%d</div>
                <div class="stat-label">Validées</div>
            </div>
            <div class="stat-card" style="--color:#EAB308">
                <div class="stat-icon">⏳</div>
                <div class="stat-value">%d</div>
                <div class="stat-label">En attente</div>
            </div>
            <div class="stat-card" style="--color:#EF4444">
                <div class="stat-icon">❌</div>
                <div class="stat-value">%d</div>
                <div class="stat-label">Rejetées</div>
            </div>
        </div>
        <div class="api-section">
            <div class="api-title">🔗 Endpoints disponibles</div>
            <a class="endpoint" href="/api/stats" target="_blank">
                <span class="method">GET</span>
                <span class="endpoint-url">/api/stats</span>
                <span class="endpoint-desc">Statistiques globales</span>
            </a>
            <a class="endpoint" href="/api/cours" target="_blank">
                <span class="method">GET</span>
                <span class="endpoint-url">/api/cours</span>
                <span class="endpoint-desc">Liste des cours</span>
            </a>
        </div>
    </div>
    <footer>© 2026 undergroundPad — ESITEC Dakar</footer>
    <script>
        // Auto-refresh stats toutes les 30s
        setTimeout(() => location.reload(), 30000);
    </script>
</body>
</html>
        """.formatted(total, validees, attente, rejetees);
    }
}
