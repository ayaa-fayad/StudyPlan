package com.example.studyplan;

import android.os.Handler;
import android.os.Looper;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Client HTTP du backend Java : les six routes REST /api/taches.
 * Les requêtes partent sur un thread de fond, les réponses reviennent sur le thread principal.
 */
public class ApiClient {

    // 10.0.2.2 est la machine hôte vue depuis l'émulateur Android.
    // Sur un téléphone réel, mettre l'adresse IP du PC, par exemple http://192.168.1.20:3000
    public static final String BASE_URL = "http://10.0.2.2:3000";

    // Adresses essayées dans l'ordre. La seconde sert avec la commande adb reverse
    // (adb reverse tcp:3000 tcp:3000), utile sur un téléphone réel.
    private static final String[] ADRESSES = {
            BASE_URL,
            "http://127.0.0.1:3000"
    };

    /** Réponse d'un appel : succès avec les données, ou échec avec un message lisible. */
    public interface Reponse<T> {
        void succes(T donnees);

        void echec(String message);
    }

    private static final ExecutorService EXECUTEUR = Executors.newSingleThreadExecutor();
    private static final Handler PRINCIPAL = new Handler(Looper.getMainLooper());

    /** GET /api/taches : toute la liste. */
    public static void lister(final Reponse<List<Tache>> reponse) {
        appeler("GET", "/api/taches", null, new Traitement<List<Tache>>() {
            @Override
            public List<Tache> traiter(String corps) throws JSONException {
                List<Tache> taches = new ArrayList<>();
                JSONArray tableau = new JSONArray(corps);
                for (int i = 0; i < tableau.length(); i++) {
                    taches.add(Tache.depuisJson(tableau.getJSONObject(i)));
                }
                return taches;
            }
        }, reponse);
    }

    /** POST /api/taches : ajouter une tâche. */
    public static void ajouter(String titre, String matiere, String date,
                               final Reponse<Tache> reponse) {
        JSONObject corps = new JSONObject();
        try {
            corps.put("titre", titre);
            corps.put("matiere", matiere);
            corps.put("date", date);
        } catch (JSONException e) {
            reponse.echec("Données invalides");
            return;
        }
        appeler("POST", "/api/taches", corps.toString(), UNE_TACHE, reponse);
    }

    /** PUT /api/taches/{id} : modifier une tâche. */
    public static void modifier(long id, String titre, String matiere, String date,
                                boolean terminee, final Reponse<Tache> reponse) {
        JSONObject corps = new JSONObject();
        try {
            corps.put("titre", titre);
            corps.put("matiere", matiere);
            corps.put("date", date);
            corps.put("terminee", terminee);
        } catch (JSONException e) {
            reponse.echec("Données invalides");
            return;
        }
        appeler("PUT", "/api/taches/" + id, corps.toString(), UNE_TACHE, reponse);
    }

    /** PATCH /api/taches/{id}/terminer : marquer comme terminée. */
    public static void terminer(long id, final Reponse<Tache> reponse) {
        appeler("PATCH", "/api/taches/" + id + "/terminer",
                "{\"terminee\":true}", UNE_TACHE, reponse);
    }

    /** DELETE /api/taches/{id} : supprimer (le serveur répond 204, sans corps). */
    public static void supprimer(long id, final Reponse<String> reponse) {
        appeler("DELETE", "/api/taches/" + id, null, new Traitement<String>() {
            @Override
            public String traiter(String corps) {
                return corps;
            }
        }, reponse);
    }

    // ----- mécanique interne -----

    private abstract static class Traitement<T> {
        abstract T traiter(String corps) throws JSONException;
    }

    private static final Traitement<Tache> UNE_TACHE = new Traitement<Tache>() {
        @Override
        public Tache traiter(String corps) throws JSONException {
            return Tache.depuisJson(new JSONObject(corps));
        }
    };

    private static <T> void appeler(final String methode, final String chemin,
                                    final String json, final Traitement<T> traitement,
                                    final Reponse<T> reponse) {

        EXECUTEUR.execute(new Runnable() {
            @Override
            public void run() {

                T resultat = null;
                String messageErreur = null;

                for (String base : ADRESSES) {

                    HttpURLConnection connexion = null;
                    boolean reponseRecue = false;

                    try {
                        URL url = new URL(base + chemin);
                        connexion = (HttpURLConnection) url.openConnection();
                        connexion.setRequestMethod(methode);
                        connexion.setConnectTimeout(5000);
                        connexion.setReadTimeout(5000);
                        connexion.setRequestProperty("Accept", "application/json");

                        if (json != null) {
                            connexion.setDoOutput(true);
                            connexion.setRequestProperty(
                                    "Content-Type", "application/json; charset=utf-8");
                            OutputStream sortie = connexion.getOutputStream();
                            sortie.write(json.getBytes(StandardCharsets.UTF_8));
                            sortie.close();
                        }

                        int code = connexion.getResponseCode();
                        reponseRecue = true;
                        messageErreur = null;

                        if (code == 204) {
                            resultat = traitement.traiter("");
                        } else if (code >= 200 && code < 300) {
                            resultat = traitement.traiter(lire(connexion.getInputStream()));
                        } else {
                            messageErreur = messageErreur(code, lire(connexion.getErrorStream()));
                        }

                    } catch (Exception e) {
                        resultat = null;
                        messageErreur = "Serveur injoignable : " + base;
                    } finally {
                        if (connexion != null) {
                            connexion.disconnect();
                        }
                    }

                    // Une réponse HTTP a été reçue : inutile d'essayer l'adresse suivante.
                    if (reponseRecue) {
                        break;
                    }
                }

                final T donnees = resultat;
                final String erreur = messageErreur;

                PRINCIPAL.post(new Runnable() {
                    @Override
                    public void run() {
                        if (erreur == null) {
                            reponse.succes(donnees);
                        } else {
                            reponse.echec(erreur);
                        }
                    }
                });
            }
        });
    }

    private static String lire(InputStream flux) throws Exception {
        if (flux == null) {
            return "";
        }
        StringBuilder texte = new StringBuilder();
        BufferedReader lecteur = new BufferedReader(
                new InputStreamReader(flux, StandardCharsets.UTF_8));
        String ligne;
        while ((ligne = lecteur.readLine()) != null) {
            texte.append(ligne);
        }
        lecteur.close();
        return texte.toString();
    }

    private static String messageErreur(int code, String corps) {
        try {
            return new JSONObject(corps).optString("erreur", "Erreur " + code);
        } catch (JSONException e) {
            return "Erreur " + code;
        }
    }
}
