package com.studyplan.backend;

import com.google.gson.JsonObject;

/** Modèle d'une tâche, avec la même forme JSON que l'application Android. */
public class Tache {

    public long id;
    public String titre;
    public String matiere;
    public String date;
    public boolean terminee;
    public String creeeLe;
    public String modifieeLe;

    public JsonObject toJson() {
        JsonObject o = new JsonObject();
        o.addProperty("id", id);
        o.addProperty("titre", titre);
        o.addProperty("matiere", matiere);
        o.addProperty("date", date);
        o.addProperty("terminee", terminee);
        o.addProperty("creeeLe", creeeLe);
        o.addProperty("modifieeLe", modifieeLe);
        return o;
    }
}
