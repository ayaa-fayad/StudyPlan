
package com.example.studyplan;

public class Tache {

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
}
