package com.studyplan.backend;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonNull;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonPrimitive;
import com.google.gson.JsonSyntaxException;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.regex.Pattern;

/** Serveur HTTP : routes REST /api/taches, validation, réponses JSON et erreurs. */
public class ApiServer {

    private static final Pattern DATE_RE = Pattern.compile("^\\d{2}/\\d{2}/\\d{4}$");
    private static final String BASE = "/api/taches";

    private final Database db;
    private final HttpServer server;
    private final Gson gson = new GsonBuilder().disableHtmlEscaping().create();

    public ApiServer(String host, int port, Database db) throws IOException {
        this.db = db;
        this.server = HttpServer.create(new InetSocketAddress(host, port), 0);
        this.server.createContext("/", this::handle);
        this.server.setExecutor(Executors.newCachedThreadPool());
    }

    public void start() {
        server.start();
    }

    private void handle(HttpExchange ex) {
        try {
            String method = ex.getRequestMethod().toUpperCase();
            String path = ex.getRequestURI().getPath();
            if (path.length() > 1 && path.endsWith("/")) {
                path = path.substring(0, path.length() - 1);
            }

            if (!path.equals(BASE) && !path.startsWith(BASE + "/")) {
                sendError(ex, 404, "Route introuvable");
                return;
            }

            String reste = path.equals(BASE) ? "" : path.substring(BASE.length() + 1);
            String[] parts = reste.isEmpty() ? new String[0] : reste.split("/");

            // /api/taches
            if (parts.length == 0) {
                if (method.equals("GET")) {
                    List<Tache> taches = db.findAll();
                    JsonArray arr = new JsonArray();
                    for (Tache t : taches) {
                        arr.add(t.toJson());
                    }
                    sendJson(ex, 200, arr);
                } else if (method.equals("POST")) {
                    creer(ex);
                } else {
                    sendError(ex, 404, "Route introuvable");
                }
                return;
            }

            // /api/taches/:id
            if (parts.length == 1) {
                Long id = parseId(parts[0]);
                if (id == null) {
                    sendError(ex, 404, "Tâche introuvable");
                    return;
                }
                switch (method) {
                    case "GET" -> {
                        Tache t = db.findById(id);
                        if (t == null) sendError(ex, 404, "Tâche introuvable");
                        else sendJson(ex, 200, t.toJson());
                    }
                    case "PUT" -> modifier(ex, id);
                    case "DELETE" -> {
                        if (db.delete(id)) {
                            ex.sendResponseHeaders(204, -1);
                            ex.close();
                        } else {
                            sendError(ex, 404, "Tâche introuvable");
                        }
                    }
                    default -> sendError(ex, 404, "Route introuvable");
                }
                return;
            }

            // /api/taches/:id/terminer
            if (parts.length == 2 && parts[1].equals("terminer") && method.equals("PATCH")) {
                Long id = parseId(parts[0]);
                if (id == null) {
                    sendError(ex, 404, "Tâche introuvable");
                    return;
                }
                JsonElement body = lireJson(ex);
                boolean terminee = !(body != null && body.isJsonObject()
                        && estFaux(body.getAsJsonObject().get("terminee")));
                if (!db.setTerminee(id, terminee)) {
                    sendError(ex, 404, "Tâche introuvable");
                    return;
                }
                sendJson(ex, 200, db.findById(id).toJson());
                return;
            }

            sendError(ex, 404, "Route introuvable");
        } catch (ErreurValidation e) {
            sendError(ex, 400, e.getMessage());
        } catch (JsonSyntaxException e) {
            sendError(ex, 400, "JSON invalide");
        } catch (Exception e) {
            e.printStackTrace();
            sendError(ex, 500, "Erreur interne du serveur");
        }
    }

    private void creer(HttpExchange ex) throws IOException {
        JsonObject body = lireObjet(ex);
        Donnees d = valider(body);
        Tache creee = db.insert(d.titre, d.matiere, d.date);
        sendJson(ex, 201, creee.toJson());
    }

    private void modifier(HttpExchange ex, long id) throws IOException {
        Tache existante = db.findById(id);
        if (existante == null) {
            sendError(ex, 404, "Tâche introuvable");
            return;
        }
        JsonObject body = lireObjet(ex);
        Donnees d = valider(body);
        boolean terminee = existante.terminee;
        JsonElement t = body.get("terminee");
        if (t != null && t.isJsonPrimitive() && t.getAsJsonPrimitive().isBoolean()) {
            terminee = t.getAsBoolean();
        }
        db.update(id, d.titre, d.matiere, d.date, terminee);
        sendJson(ex, 200, db.findById(id).toJson());
    }

    // ---------- Lecture du corps JSON ----------

    private JsonElement lireJson(HttpExchange ex) throws IOException {
        byte[] bytes = ex.getRequestBody().readAllBytes();
        String texte = new String(bytes, StandardCharsets.UTF_8).trim();
        if (texte.isEmpty()) {
            return JsonNull.INSTANCE;
        }
        return JsonParser.parseString(texte);
    }

    private JsonObject lireObjet(HttpExchange ex) throws IOException {
        JsonElement el = lireJson(ex);
        if (el != null && el.isJsonObject()) {
            return el.getAsJsonObject();
        }
        return new JsonObject();
    }

    // ---------- Validation ----------

    private record Donnees(String titre, String matiere, String date) {}

    /** Exception levée quand les données envoyées par le client sont invalides (réponse 400). */
    private static class ErreurValidation extends RuntimeException {
        ErreurValidation(String message) {
            super(message);
        }
    }

    /** Valide titre, matiere et date. Lève ErreurValidation si une donnée est invalide. */
    private Donnees valider(JsonObject body) {
        String titre = texte(body, "titre");
        String matiere = texte(body, "matiere");
        String date = texte(body, "date");

        if (titre.isEmpty() || matiere.isEmpty() || date.isEmpty()) {
            throw new ErreurValidation("Veuillez remplir tous les champs (titre, matiere, date)");
        }
        if (!DATE_RE.matcher(date).matches()) {
            throw new ErreurValidation("La date doit être au format JJ/MM/AAAA");
        }
        return new Donnees(titre, matiere, date);
    }

    private static String texte(JsonObject body, String cle) {
        JsonElement el = body.get(cle);
        if (el == null || !el.isJsonPrimitive()) {
            return "";
        }
        JsonPrimitive p = el.getAsJsonPrimitive();
        return p.isString() ? p.getAsString().trim() : "";
    }

    private static boolean estFaux(JsonElement el) {
        return el != null && el.isJsonPrimitive() && el.getAsJsonPrimitive().isBoolean()
                && !el.getAsBoolean();
    }

    private static Long parseId(String s) {
        if (s == null || s.isEmpty() || s.length() > 18) {
            return null;
        }
        for (int i = 0; i < s.length(); i++) {
            if (!Character.isDigit(s.charAt(i))) {
                return null;
            }
        }
        return Long.parseLong(s);
    }

    // ---------- Réponses HTTP ----------

    private void sendJson(HttpExchange ex, int status, JsonElement el) throws IOException {
        byte[] bytes = gson.toJson(el).getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
        ex.sendResponseHeaders(status, bytes.length);
        try (OutputStream os = ex.getResponseBody()) {
            os.write(bytes);
        }
    }

    private void sendError(HttpExchange ex, int status, String message) {
        try {
            JsonObject o = new JsonObject();
            o.addProperty("erreur", message);
            sendJson(ex, status, o);
        } catch (IOException e) {
            ex.close();
        }
    }
}
