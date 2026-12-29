package com.example.studyplan;

import org.json.JSONObject;

public class Tache {

    long id;
    String titre;
    String matiere;
    String date;
    boolean terminee;

    public Tache(String titre, String matiere, String date) {
        this.titre = titre;
        this.matiere = matiere;
        this.date = date;
        this.terminee = false;
    }

    /** Construit une tâche depuis le JSON du backend. */
    static Tache depuisJson(JSONObject objet) {
        Tache tache = new Tache(
                objet.optString("titre"),
                objet.optString("matiere"),
                objet.optString("date")
        );
        tache.id = objet.optLong("id");
        tache.terminee = objet.optBoolean("terminee", false);
        return tache;
    }
}
